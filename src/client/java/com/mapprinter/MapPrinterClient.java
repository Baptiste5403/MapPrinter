package com.mapprinter;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URI;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import javax.imageio.ImageIO;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MapPrinterClient implements ClientModInitializer {
  public static final Logger LOGGER = LoggerFactory.getLogger("mapprinter");

  // Variables de la grille
  private boolean isGridActive = false;
  private boolean wasGKeyDown = false;
  private boolean wasBKeyDown = false;
  private boolean wasVKeyDown = false;
  private final Map<BlockPos, BlockState> savedBlocks = new HashMap<>();
  private int lastStartX = -999999;
  private int lastStartZ = -999999;

  // États du bot imprimeur
  private enum PrintState {
    IDLE,
    READY_TO_PRINT,
    BUILDING,
    WAITING_FOR_CLEAR,
    CLEARING
  }

  private PrintState currentState = PrintState.IDLE;

  // Variables globales d'impression
  private BlockState[][] gridDithered = null;
  private BlockState[][] gridPixelByPixel = null;
  private final Previsualisation previsualisation = new Previsualisation();

  private int totalMapsX = 0;
  private int totalMapsY = 0;
  private int currentPrintX = 0;
  private int currentPrintY = 0;
  private int baseWorldStartX = 0;
  private int baseWorldStartZ = 0;

  private final Queue<String> commandQueue = new LinkedList<>();
  private int commandsPerTick = 20;

  @Override
  public void onInitializeClient() {
    LOGGER.info("MapPrinter mod has been initialized!");

    File localDir = FabricLoader.getInstance().getGameDir().resolve("mapprinter").toFile();
    if (!localDir.exists()) localDir.mkdirs();

    // Gestion des touches et du bot
    ClientTickEvents.END_CLIENT_TICK.register(
        client -> {
          if (client.player == null || client.level == null) return;

          if (client.screen != null && !(client.screen instanceof Previsualisation.PreviewScreen))
            return;

          // Touche G : grille
          boolean isGKeyDown = InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_G);
          if (isGKeyDown && !wasGKeyDown && client.screen == null) {
            isGridActive = !isGridActive;
            client.player.displayClientMessage(
                Component.translatable(
                    isGridActive ? "mapprinter.grid.active" : "mapprinter.grid.inactive"),
                true);
            if (!isGridActive) restoreBlocks(client);
          }
          wasGKeyDown = isGKeyDown;

          // Touche V : prévisualisation
          boolean isVKeyDown = InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_V);
          if (isVKeyDown && !wasVKeyDown) {
            if (currentState == PrintState.READY_TO_PRINT) {
              if (client.screen instanceof Previsualisation.PreviewScreen) {
                client.setScreen(null);
              } else {
                client.setScreen(previsualisation.new PreviewScreen());
              }
            }
          }
          wasVKeyDown = isVKeyDown;

          // Touche B : action principale
          boolean isBKeyDown = InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_B);
          if (isBKeyDown && !wasBKeyDown && client.screen == null) {
            if (currentState == PrintState.READY_TO_PRINT) {
              currentState = PrintState.BUILDING;
              client.player.displayClientMessage(
                  Component.translatable("mapprinter.print.start"), false);
              queueNextBuildChunk(client);
            } else if (currentState == PrintState.WAITING_FOR_CLEAR) {
              startClearingJob(client);
            } else if (currentState == PrintState.BUILDING) {
              client.player.displayClientMessage(
                  Component.translatable("mapprinter.print.in_progress"), false);
            } else if (currentState == PrintState.CLEARING) {
              client.player.displayClientMessage(
                  Component.translatable("mapprinter.print.clearing"), false);
            }
          }
          wasBKeyDown = isBKeyDown;

          // Le bot
          if (!commandQueue.isEmpty() && client.screen == null) {
            for (int i = 0; i < commandsPerTick && !commandQueue.isEmpty(); i++) {
              String cmd = commandQueue.poll();
              client.player.connection.sendCommand(cmd);
            }

            if (commandQueue.isEmpty()) {
              if (currentState == PrintState.BUILDING) {
                if (currentPrintY < totalMapsY) {
                  queueNextBuildChunk(client);
                } else {
                  currentState = PrintState.WAITING_FOR_CLEAR;
                  client.player.displayClientMessage(
                      Component.translatable("mapprinter.print.finished"), false);
                }
              } else if (currentState == PrintState.CLEARING) {
                currentState = PrintState.IDLE;
                gridDithered = null;
                gridPixelByPixel = null;
                previsualisation.clear();
                client.player.displayClientMessage(
                    Component.translatable("mapprinter.print.cleared"), false);
              }
            }
          }

          // Dessin de la grille
          if (isGridActive) {
            double playerX = client.player.getX();
            double playerZ = client.player.getZ();
            int startX = (int) Math.floor((playerX + 64.0) / 128.0) * 128 - 64;
            int startZ = (int) Math.floor((playerZ + 64.0) / 128.0) * 128 - 64;

            if (savedBlocks.isEmpty() || startX != lastStartX || startZ != lastStartZ) {
              restoreBlocks(client);
              lastStartX = startX;
              lastStartZ = startZ;
              drawPillar(client, startX, startZ);
              drawPillar(client, startX + 127, startZ);
              drawPillar(client, startX, startZ + 127);
              drawPillar(client, startX + 127, startZ + 127);
            }
          }
        });

    // Syntaxe de la commande
    ClientCommandRegistrationCallback.EVENT.register(
        (dispatcher, registryAccess) -> {
          dispatcher.register(
              ClientCommandManager.literal("mapprinter")
                  .then(
                      ClientCommandManager.argument("type", StringArgumentType.word())
                          .suggests(
                              (context, builder) -> {
                                builder.suggest("local");
                                builder.suggest("url");
                                return builder.buildFuture();
                              })
                          .then(
                              ClientCommandManager.argument("source", StringArgumentType.string())
                                  .then(
                                      ClientCommandManager.argument(
                                              "width", IntegerArgumentType.integer(1, 20))
                                          .then(
                                              ClientCommandManager.argument(
                                                      "height", IntegerArgumentType.integer(1, 20))
                                                  .executes(
                                                      context -> {
                                                        String type =
                                                            StringArgumentType.getString(
                                                                context, "type");
                                                        String source =
                                                            StringArgumentType.getString(
                                                                context, "source");
                                                        int width =
                                                            IntegerArgumentType.getInteger(
                                                                context, "width");
                                                        int height =
                                                            IntegerArgumentType.getInteger(
                                                                context, "height");
                                                        processImageCommand(
                                                            type,
                                                            source,
                                                            width,
                                                            height,
                                                            commandsPerTick);
                                                        return 1;
                                                      })
                                                  .then(
                                                      ClientCommandManager.argument(
                                                              "tick",
                                                              IntegerArgumentType.integer(1))
                                                          .executes(
                                                              context -> {
                                                                String type =
                                                                    StringArgumentType.getString(
                                                                        context, "type");
                                                                String source =
                                                                    StringArgumentType.getString(
                                                                        context, "source");
                                                                int width =
                                                                    IntegerArgumentType.getInteger(
                                                                        context, "width");
                                                                int height =
                                                                    IntegerArgumentType.getInteger(
                                                                        context, "height");
                                                                int tick =
                                                                    IntegerArgumentType.getInteger(
                                                                        context, "tick");
                                                                processImageCommand(
                                                                    type, source, width, height,
                                                                    tick);
                                                                return 1;
                                                              })))))));
        });
  }

  private BlockState[][] getActiveGrid() {
    return previsualisation.getActiveGrid();
  }

  // Construction d'une tuile
  private void queueNextBuildChunk(Minecraft client) {
    int buildY = 319;
    int tileWorldX = baseWorldStartX + (currentPrintX * 128);
    int tileWorldZ = baseWorldStartZ + (currentPrintY * 128);

    BlockState[][] activeGrid = getActiveGrid();

    commandQueue.add(
        "fill "
            + tileWorldX
            + " "
            + buildY
            + " "
            + tileWorldZ
            + " "
            + (tileWorldX + 127)
            + " "
            + buildY
            + " "
            + (tileWorldZ + 127)
            + " air");

    int imgStartX = currentPrintX * 128;
    int imgStartY = currentPrintY * 128;

    for (int z = 0; z < 128; z++) {
      BlockState currentLineBlock = null;
      int lineStartX = 0;

      for (int x = 0; x < 128; x++) {
        BlockState targetBlock = activeGrid[imgStartX + x][imgStartY + z];

        if (targetBlock != currentLineBlock) {
          if (currentLineBlock != null) {
            String blockName =
                BuiltInRegistries.BLOCK.getKey(currentLineBlock.getBlock()).toString();
            if (lineStartX == x - 1) {
              commandQueue.add(
                  "setblock "
                      + (tileWorldX + lineStartX)
                      + " "
                      + buildY
                      + " "
                      + (tileWorldZ + z)
                      + " "
                      + blockName);
            } else {
              commandQueue.add(
                  "fill "
                      + (tileWorldX + lineStartX)
                      + " "
                      + buildY
                      + " "
                      + (tileWorldZ + z)
                      + " "
                      + (tileWorldX + x - 1)
                      + " "
                      + buildY
                      + " "
                      + (tileWorldZ + z)
                      + " "
                      + blockName);
            }
          }
          currentLineBlock = targetBlock;
          lineStartX = x;
        }
      }
      if (currentLineBlock != null) {
        String blockName = BuiltInRegistries.BLOCK.getKey(currentLineBlock.getBlock()).toString();
        commandQueue.add(
            "fill "
                + (tileWorldX + lineStartX)
                + " "
                + buildY
                + " "
                + (tileWorldZ + z)
                + " "
                + (tileWorldX + 127)
                + " "
                + buildY
                + " "
                + (tileWorldZ + z)
                + " "
                + blockName);
      }
    }

    currentPrintX++;
    if (currentPrintX >= totalMapsX) {
      currentPrintX = 0;
      currentPrintY++;
    }
  }

  // Nettoyage
  private void startClearingJob(Minecraft client) {
    currentState = PrintState.CLEARING;
    for (int cy = 0; cy < totalMapsY; cy++) {
      for (int cx = 0; cx < totalMapsX; cx++) {
        int tileWorldX = baseWorldStartX + (cx * 128);
        int tileWorldZ = baseWorldStartZ + (cy * 128);
        commandQueue.add(
            "fill "
                + tileWorldX
                + " "
                + 319
                + " "
                + tileWorldZ
                + " "
                + (tileWorldX + 127)
                + " "
                + 319
                + " "
                + (tileWorldZ + 127)
                + " air");
      }
    }
  }

  // Traitement global
  private void processImageCommand(String type, String source, int width, int height, int tick) {
    Minecraft client = Minecraft.getInstance();
    if (client.player == null) return;

    if (currentState == PrintState.READY_TO_PRINT) {
      currentState = PrintState.IDLE;
      commandQueue.clear();
      previsualisation.clear();
      gridDithered = null;
      gridPixelByPixel = null;
    } else if (currentState != PrintState.IDLE) {
      client.player.displayClientMessage(Component.translatable("mapprinter.error.busy"), false);
      return;
    }

    this.commandsPerTick = tick;

    double playerX = client.player.getX();
    double playerZ = client.player.getZ();
    baseWorldStartX = (int) Math.floor((playerX + 64.0) / 128.0) * 128 - 64;
    baseWorldStartZ = (int) Math.floor((playerZ + 64.0) / 128.0) * 128 - 64;

    client.player.displayClientMessage(Component.translatable("mapprinter.loading"), false);

    CompletableFuture.runAsync(
        () -> {
          try {
            BufferedImage originalImage = null;

            if (type.equalsIgnoreCase("url")) {
              originalImage = ImageIO.read(URI.create(source).toURL());
            } else if (type.equalsIgnoreCase("local")) {
              File dir = FabricLoader.getInstance().getGameDir().resolve("mapprinter").toFile();
              File imgFile = new File(dir, source);
              if (!imgFile.exists()) throw new Exception("mapprinter.error.not_found");
              originalImage = ImageIO.read(imgFile);
            }

            if (originalImage == null) throw new Exception("mapprinter.error.invalid_format");

            int targetWidth = width * 128;
            int targetHeight = height * 128;
            BufferedImage resizedImage =
                new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = resizedImage.createGraphics();
            g2d.setRenderingHint(
                java.awt.RenderingHints.KEY_INTERPOLATION,
                java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2d.drawImage(originalImage, 0, 0, targetWidth, targetHeight, null);
            g2d.dispose();

            gridDithered = BlockPalette.convertImageWithDithering(resizedImage);
            gridPixelByPixel = BlockPalette.convertImagePixelByPixel(resizedImage);
            previsualisation.setGrids(gridDithered, gridPixelByPixel);

            totalMapsX = width;
            totalMapsY = height;
            currentPrintX = 0;
            currentPrintY = 0;
            commandQueue.clear();

            currentState = PrintState.READY_TO_PRINT;

            client.execute(
                () -> {
                  client.player.displayClientMessage(
                      Component.translatable("mapprinter.ready"), false);
                });

          } catch (Exception e) {
            final String errorMsg = e.getMessage() != null ? e.getMessage() : e.toString();
            client.execute(
                () -> {
                  Component msg;
                  if (errorMsg.startsWith("mapprinter.")) {
                    msg =
                        Component.translatable(
                            "mapprinter.error.prefix", Component.translatable(errorMsg));
                  } else {
                    msg = Component.translatable("mapprinter.error.prefix", errorMsg);
                  }
                  client.player.displayClientMessage(msg, false);
                });
          }
        });
  }

  // Grille
  private void drawPillar(Minecraft client, int x, int z) {
    for (int y = -64; y <= 319; y += 3) {
      BlockPos pos = new BlockPos(x, y, z);
      BlockState currentState = client.level.getBlockState(pos);
      savedBlocks.put(pos, currentState);
      client.level.setBlock(pos, Blocks.RED_STAINED_GLASS.defaultBlockState(), 3);
    }
  }

  private void restoreBlocks(Minecraft client) {
    for (Map.Entry<BlockPos, BlockState> entry : savedBlocks.entrySet()) {
      client.level.setBlock(entry.getKey(), entry.getValue(), 3);
    }
    savedBlocks.clear();
  }
}
