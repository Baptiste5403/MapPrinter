package com.mapprinter;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URI;
import javax.imageio.ImageIO;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.level.block.state.BlockState;

public class ImageLoader {
  public static class LoadedImageData {
    public final BlockState[][] gridDithered;
    public final BlockState[][] gridPixelByPixel;

    public LoadedImageData(BlockState[][] dithered, BlockState[][] pixelByPixel) {
      this.gridDithered = dithered;
      this.gridPixelByPixel = pixelByPixel;
    }
  }

  public static LoadedImageData loadImage(String type, String source, int width, int height)
      throws Exception {
    if (width <= 0 || height <= 0 || (width * height) > 25) {
      throw new Exception("mapprinter.error.too_large");
    }

    BufferedImage originalImage = null;

    if (type.equalsIgnoreCase("url")) {
      originalImage = ImageIO.read(URI.create(source).toURL());
    } else if (type.equalsIgnoreCase("local")) {
      File dir = FabricLoader.getInstance().getGameDir().resolve("mapprinter").toFile();
      File imgFile = new File(dir, source);
      if (!imgFile.exists())
        throw new Exception("mapprinter.error.not_found");
      originalImage = ImageIO.read(imgFile);
    }

    if (originalImage == null)
      throw new Exception("mapprinter.error.invalid_format");

    int targetWidth = width * 128;
    int targetHeight = height * 128;
    BufferedImage resizedImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
    Graphics2D g2d = resizedImage.createGraphics();
    g2d.setRenderingHint(
        RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
    g2d.drawImage(originalImage, 0, 0, targetWidth, targetHeight, null);
    g2d.dispose();

    BlockState[][] gridDithered = BlockPalette.convertImageWithDithering(resizedImage);
    BlockState[][] gridPixelByPixel = BlockPalette.convertImagePixelByPixel(resizedImage);

    return new LoadedImageData(gridDithered, gridPixelByPixel);
  }
}