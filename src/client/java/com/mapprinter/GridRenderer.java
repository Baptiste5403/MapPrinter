package com.mapprinter;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.lwjgl.glfw.GLFW;

public class GridRenderer {
  private boolean isGridActive = false;
  private boolean wasGKeyDown = false;
  private final Map<BlockPos, BlockState> savedBlocks = new HashMap<>();
  private int lastStartX = -999999;
  private int lastStartZ = -999999;

  public void handleTick(Minecraft client) {
    if (client.player == null || client.level == null)
      return;
    if (client.screen != null && !(client.screen instanceof Previsualisation.PreviewScreen))
      return;

    boolean isGKeyDown = InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_G);
    if (isGKeyDown && !wasGKeyDown && client.screen == null) {
      isGridActive = !isGridActive;
      client.player.displayClientMessage(
          Component.translatable(
              isGridActive ? "mapprinter.grid.active" : "mapprinter.grid.inactive"),
          true);
      if (!isGridActive)
        restoreBlocks(client);
    }
    wasGKeyDown = isGKeyDown;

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
  }

  private void drawPillar(Minecraft client, int x, int z) {
    for (int y = -64; y <= 319; y += 3) {
      BlockPos pos = new BlockPos(x, y, z);
      BlockState currentState = client.level.getBlockState(pos);
      savedBlocks.put(pos, currentState);
      client.level.setBlock(pos, Blocks.RED_STAINED_GLASS.defaultBlockState(), 3);
    }
  }

  public void restoreBlocks(Minecraft client) {
    if (client.level == null)
      return;
    for (Map.Entry<BlockPos, BlockState> entry : savedBlocks.entrySet()) {
      client.level.setBlock(entry.getKey(), entry.getValue(), 3);
    }
    savedBlocks.clear();
  }

  public boolean isGridActive() {
    return isGridActive;
  }
}