package com.mapprinter;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.lwjgl.glfw.GLFW;

public class PrintManager {
  public enum PrintState {
    IDLE,
    READY_TO_PRINT,
    BUILDING,
    WAITING_BEFORE_MAPPING,
    AUTO_MAPPING,
    WAITING_FOR_CLEAR,
    CLEARING
  }

  private PrintState currentState = PrintState.IDLE;

  private BlockState[][] gridDithered = null;
  private BlockState[][] gridPixelByPixel = null;
  private final Previsualisation previsualisation = new Previsualisation();
  private final AutoMapHandler autoMapHandler = new AutoMapHandler();

  private int totalMapsX = 0;
  private int totalMapsY = 0;
  private int baseWorldStartX = 0;
  private int baseWorldStartZ = 0;

  private ResourceKey<Level> targetDimension = null;
  private ClientPacketListener targetConnection = null;

  private final Queue<PrintCommand> commandQueue = new LinkedList<>();
  private final Queue<PrintCommand> pendingRetryQueue = new LinkedList<>();
  private final List<PrintCommand> lastSentCommandsThisTick = new ArrayList<>();
  private long lastNotificationTime = 0;
  private int commandsPerTick = 20;

  private boolean wasBKeyDown = false;
  private boolean wasVKeyDown = false;
  private int buildToMapDelay = 0;
  private boolean hasTeleportedToBuildStart = false;

  public PrintState getCurrentState() {
    return currentState;
  }

  public Previsualisation getPrevisualisation() {
    return previsualisation;
  }

  public boolean handleChatError(Component message) {
    if (message != null
        && (currentState == PrintState.BUILDING
            || currentState == PrintState.CLEARING
            || currentState == PrintState.AUTO_MAPPING)) {
      if (InventoryHelper.isUnloadedOrFailedMessage(message)) {
        if (!lastSentCommandsThisTick.isEmpty()) {
          pendingRetryQueue.addAll(lastSentCommandsThisTick);
          lastSentCommandsThisTick.clear();
        }
        return true;
      }
    }
    return false;
  }

  public void resetPrintJob() {
    currentState = PrintState.IDLE;
    commandQueue.clear();
    pendingRetryQueue.clear();
    lastSentCommandsThisTick.clear();
    previsualisation.clear();
    gridDithered = null;
    gridPixelByPixel = null;
    targetDimension = null;
    targetConnection = null;
    hasTeleportedToBuildStart = false;
    autoMapHandler.reset();
  }

  public void handleTick(Minecraft client) {
    if (currentState != PrintState.IDLE) {
      if (client.player == null || client.level == null) {
        resetPrintJob();
        return;
      }
      if (targetDimension != null && !client.level.dimension().equals(targetDimension)) {
        resetPrintJob();
        return;
      }
      if (targetConnection != null && client.player.connection != targetConnection) {
        resetPrintJob();
        return;
      }
    }

    if (client.player == null || client.level == null)
      return;
    if (client.screen != null && !(client.screen instanceof Previsualisation.PreviewScreen))
      return;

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
        startBuildingJob(client);
      } else if (currentState == PrintState.WAITING_FOR_CLEAR) {
        startClearingJob(client);
      } else if (currentState == PrintState.BUILDING || currentState == PrintState.AUTO_MAPPING) {
        commandQueue.clear();
        pendingRetryQueue.clear();
        lastSentCommandsThisTick.clear();
        currentState = PrintState.WAITING_FOR_CLEAR;
        client.player.displayClientMessage(
            Component.translatable("mapprinter.print.stopped"), false);
      } else if (currentState == PrintState.CLEARING) {
        client.player.displayClientMessage(
            Component.translatable("mapprinter.print.clearing"), false);
      }
    }
    wasBKeyDown = isBKeyDown;

    // Attente post-construction
    if (currentState == PrintState.WAITING_BEFORE_MAPPING && client.screen == null) {
      if (buildToMapDelay > 0) {
        buildToMapDelay--;
        return;
      }
      currentState = PrintState.AUTO_MAPPING;
      autoMapHandler.start(client, totalMapsX, totalMapsY, baseWorldStartX, baseWorldStartZ);
      return;
    }

    // Auto-mapping
    if (currentState == PrintState.AUTO_MAPPING && client.screen == null) {
      if (autoMapHandler.handleTick(client)) {
        currentState = PrintState.WAITING_FOR_CLEAR;
      }
      return;
    }

    // Traitement des commandes de construction ou nettoyage
    if ((currentState == PrintState.BUILDING || currentState == PrintState.CLEARING) && client.screen == null) {
      Map<Long, Boolean> chunkCache = new HashMap<>();

      if (!pendingRetryQueue.isEmpty() && client.level != null) {
        Iterator<PrintCommand> it = pendingRetryQueue.iterator();
        while (it.hasNext()) {
          PrintCommand cmd = it.next();
          if (cmd.isLoaded(client.level, chunkCache)) {
            it.remove();
            commandQueue.add(cmd);
          }
        }
      }

      lastSentCommandsThisTick.clear();
      for (int i = 0; i < commandsPerTick && !commandQueue.isEmpty(); i++) {
        PrintCommand cmd = commandQueue.peek();
        if (cmd.isLoaded(client.level, chunkCache)) {
          commandQueue.poll();
          client.player.connection.sendCommand(cmd.getCommand());
          lastSentCommandsThisTick.add(cmd);

          if (currentState == PrintState.BUILDING && !hasTeleportedToBuildStart) {
            hasTeleportedToBuildStart = true;
            client.player.connection.sendCommand(
                "tp @s " + baseWorldStartX + " 320 " + baseWorldStartZ + " -45 0");
          }
        } else {
          commandQueue.poll();
          pendingRetryQueue.add(cmd);
        }
      }

      if (commandQueue.isEmpty() && !pendingRetryQueue.isEmpty()) {
        long now = System.currentTimeMillis();
        if (now - lastNotificationTime > 3000) {
          lastNotificationTime = now;
          int count = pendingRetryQueue.size();
          String key = (count > 1) ? "mapprinter.print.waiting_chunks_plural"
              : "mapprinter.print.waiting_chunks_single";
          client.player.displayClientMessage(
              Component.translatable(key, count).withStyle(ChatFormatting.YELLOW),
              true);
        }
      }

      if (commandQueue.isEmpty() && pendingRetryQueue.isEmpty()) {
        if (currentState == PrintState.BUILDING) {
          currentState = PrintState.WAITING_BEFORE_MAPPING;
          buildToMapDelay = 40;
          client.player.displayClientMessage(
              Component.translatable("mapprinter.print.build_complete"), false);
        } else if (currentState == PrintState.CLEARING) {
          resetPrintJob();
          client.player.displayClientMessage(
              Component.translatable("mapprinter.print.cleared"), false);
        }
      }
    }
  }

  public void processImageCommand(String type, String source, int width, int height, int tick) {
    Minecraft client = Minecraft.getInstance();
    if (client.player == null)
      return;

    if (currentState == PrintState.READY_TO_PRINT) {
      resetPrintJob();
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
            ImageLoader.LoadedImageData data = ImageLoader.loadImage(type, source, width, height);

            gridDithered = data.gridDithered;
            gridPixelByPixel = data.gridPixelByPixel;
            previsualisation.setGrids(gridDithered, gridPixelByPixel);

            this.totalMapsX = width;
            this.totalMapsY = height;
            this.commandQueue.clear();
            this.pendingRetryQueue.clear();
            this.lastSentCommandsThisTick.clear();

            client.execute(
                () -> {
                  if (client.level != null) {
                    this.targetDimension = client.level.dimension();
                  }
                  if (client.player != null) {
                    this.targetConnection = client.player.connection;
                  }
                  this.currentState = PrintState.READY_TO_PRINT;
                  client.player.displayClientMessage(
                      Component.translatable("mapprinter.ready"), false);
                });

          } catch (Exception e) {
            final String errorMsg = e.getMessage() != null ? e.getMessage() : e.toString();
            client.execute(
                () -> {
                  Component msg;
                  if (errorMsg.startsWith("mapprinter.")) {
                    msg = Component.translatable(
                        "mapprinter.error.prefix", Component.translatable(errorMsg));
                  } else {
                    msg = Component.translatable("mapprinter.error.prefix", errorMsg);
                  }
                  client.player.displayClientMessage(msg, false);
                });
          }
        });
  }

  private void startBuildingJob(Minecraft client) {
    if (client.level != null) {
      this.targetDimension = client.level.dimension();
    }
    if (client.player != null) {
      this.targetConnection = client.player.connection;
    }
    this.hasTeleportedToBuildStart = false;

    commandQueue.addAll(
        PrintCommandGenerator.generateBuildCommands(
            previsualisation.getActiveGrid(), totalMapsX, totalMapsY, baseWorldStartX, baseWorldStartZ));
  }

  private void startClearingJob(Minecraft client) {
    if (client.level != null) {
      this.targetDimension = client.level.dimension();
    }
    if (client.player != null) {
      this.targetConnection = client.player.connection;
    }

    currentState = PrintState.CLEARING;
    commandQueue.addAll(
        PrintCommandGenerator.generateClearCommands(
            totalMapsX, totalMapsY, baseWorldStartX, baseWorldStartZ));
  }
}