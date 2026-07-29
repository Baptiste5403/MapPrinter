package com.mapprinter;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

public class Previsualisation {
  public static class PreviewRect {
    public int x1, y1, x2, y2, color;

    public PreviewRect(int x1, int y1, int x2, int y2, int color) {
      this.x1 = x1;
      this.y1 = y1;
      this.x2 = x2;
      this.y2 = y2;
      this.color = color;
    }
  }

  private final List<PreviewRect> previewRects = new ArrayList<>();
  private int previewDrawW = 0;
  private int previewDrawH = 0;
  private boolean useDithering = true;

  private BlockState[][] gridDithered = null;
  private BlockState[][] gridPixelByPixel = null;

  public void setGrids(BlockState[][] dithered, BlockState[][] pixelByPixel) {
    this.gridDithered = dithered;
    this.gridPixelByPixel = pixelByPixel;
    generatePreviewRects();
  }

  public boolean hasGrids() {
    return gridDithered != null && gridPixelByPixel != null;
  }

  public boolean isUseDithering() {
    return useDithering;
  }

  public BlockState[][] getActiveGrid() {
    return useDithering ? gridDithered : gridPixelByPixel;
  }

  public void clear() {
    previewRects.clear();
    gridDithered = null;
    gridPixelByPixel = null;
    previewDrawW = 0;
    previewDrawH = 0;
  }

  public void generatePreviewRects() {
    previewRects.clear();
    BlockState[][] activeGrid = getActiveGrid();
    if (activeGrid == null) return;

    int imgW = activeGrid.length;
    int imgH = activeGrid[0].length;

    int MAX_PREVIEW_DIM = 75;
    float scale =
        Math.max(1.0f, Math.max((float) imgW / MAX_PREVIEW_DIM, (float) imgH / MAX_PREVIEW_DIM));

    previewDrawW = (int) Math.ceil(imgW / scale);
    previewDrawH = (int) Math.ceil(imgH / scale);

    for (int py = 0; py < previewDrawH; py++) {
      int runStartX = 0;
      int currentRunColor = -1;

      for (int px = 0; px < previewDrawW; px++) {
        int startX = (int) (px * scale);
        int startY = (int) (py * scale);
        int endX = Math.min(imgW, (int) ((px + 1) * scale));
        int endY = Math.min(imgH, (int) ((py + 1) * scale));

        int r = 0, g = 0, b = 0, count = 0;
        for (int x = startX; x < endX; x++) {
          for (int y = startY; y < endY; y++) {
            Color c = BlockPalette.getColor(activeGrid[x][y]);
            r += c.getRed();
            g += c.getGreen();
            b += c.getBlue();
            count++;
          }
        }

        int avgColor = 0xFF000000;
        if (count > 0) {
          int rAvg = (r / count) / 4 * 4;
          int gAvg = (g / count) / 4 * 4;
          int bAvg = (b / count) / 4 * 4;
          avgColor |= (rAvg << 16) | (gAvg << 8) | bAvg;
        }

        if (px == 0) {
          currentRunColor = avgColor;
          runStartX = px;
        } else if (avgColor != currentRunColor) {
          previewRects.add(new PreviewRect(runStartX, py, px, py + 1, currentRunColor));
          currentRunColor = avgColor;
          runStartX = px;
        }
      }
      previewRects.add(new PreviewRect(runStartX, py, previewDrawW, py + 1, currentRunColor));
    }
  }

  public class PreviewScreen extends Screen {
    public PreviewScreen() {
      super(Component.translatable("mapprinter.preview.title"));
    }

    @Override
    protected void init() {
      this.addRenderableWidget(
          net.minecraft.client.gui.components.Button.builder(
                  Component.translatable(
                      "mapprinter.preview.mode",
                      Component.translatable(
                          useDithering
                              ? "mapprinter.preview.dithering"
                              : "mapprinter.preview.pixel")),
                  button -> {
                    useDithering = !useDithering;
                    button.setMessage(
                        Component.translatable(
                            "mapprinter.preview.mode",
                            Component.translatable(
                                useDithering
                                    ? "mapprinter.preview.dithering"
                                    : "mapprinter.preview.pixel")));
                    generatePreviewRects();
                  })
              .bounds(10, 10, 180, 20)
              .build());

      this.addRenderableWidget(
          net.minecraft.client.gui.components.Button.builder(
                  Component.literal("X"),
                  button -> {
                    this.minecraft.setScreen(null);
                  })
              .bounds(this.width - 30, 10, 20, 20)
              .build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      graphics.fill(0, 0, this.width, this.height, 0xDD000000);

      if (!previewRects.isEmpty() && previewDrawW > 0 && previewDrawH > 0) {
        float uiScale =
            Math.min(
                (float) (this.width - 40) / previewDrawW,
                (float) (this.height - 60) / previewDrawH);
        int startX = (this.width - (int) (previewDrawW * uiScale)) / 2;
        int startY = (this.height - (int) (previewDrawH * uiScale)) / 2 + 15;

        for (PreviewRect r : previewRects) {
          graphics.fill(
              startX + (int) (r.x1 * uiScale),
              startY + (int) (r.y1 * uiScale),
              startX + (int) (r.x2 * uiScale),
              startY + (int) (r.y2 * uiScale),
              r.color);
        }
      }
      super.render(graphics, mouseX, mouseY, partialTick);
    }
  }
}
