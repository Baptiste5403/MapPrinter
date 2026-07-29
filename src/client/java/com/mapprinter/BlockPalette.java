package com.mapprinter;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class BlockPalette {
  private static final Map<BlockState, Color> BLOCK_PALETTE = new HashMap<>();

  static {
    initPalette();
  }

  private static void initPalette() {
    // Les bétons
    BLOCK_PALETTE.put(Blocks.WHITE_CONCRETE.defaultBlockState(), new Color(207, 213, 214));
    BLOCK_PALETTE.put(Blocks.ORANGE_CONCRETE.defaultBlockState(), new Color(224, 97, 0));
    BLOCK_PALETTE.put(Blocks.MAGENTA_CONCRETE.defaultBlockState(), new Color(169, 48, 159));
    BLOCK_PALETTE.put(Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState(), new Color(36, 137, 199));
    BLOCK_PALETTE.put(Blocks.YELLOW_CONCRETE.defaultBlockState(), new Color(240, 175, 21));
    BLOCK_PALETTE.put(Blocks.LIME_CONCRETE.defaultBlockState(), new Color(94, 168, 24));
    BLOCK_PALETTE.put(Blocks.PINK_CONCRETE.defaultBlockState(), new Color(213, 101, 142));
    BLOCK_PALETTE.put(Blocks.GRAY_CONCRETE.defaultBlockState(), new Color(54, 57, 61));
    BLOCK_PALETTE.put(Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), new Color(125, 125, 115));
    BLOCK_PALETTE.put(Blocks.CYAN_CONCRETE.defaultBlockState(), new Color(21, 119, 136));
    BLOCK_PALETTE.put(Blocks.PURPLE_CONCRETE.defaultBlockState(), new Color(100, 31, 151));
    BLOCK_PALETTE.put(Blocks.BLUE_CONCRETE.defaultBlockState(), new Color(44, 46, 143));
    BLOCK_PALETTE.put(Blocks.BROWN_CONCRETE.defaultBlockState(), new Color(96, 59, 31));
    BLOCK_PALETTE.put(Blocks.GREEN_CONCRETE.defaultBlockState(), new Color(73, 91, 36));
    BLOCK_PALETTE.put(Blocks.RED_CONCRETE.defaultBlockState(), new Color(142, 32, 32));
    BLOCK_PALETTE.put(Blocks.BLACK_CONCRETE.defaultBlockState(), new Color(8, 10, 15));

    // Les laines
    BLOCK_PALETTE.put(Blocks.WHITE_WOOL.defaultBlockState(), new Color(233, 236, 236));
    BLOCK_PALETTE.put(Blocks.ORANGE_WOOL.defaultBlockState(), new Color(240, 118, 19));
    BLOCK_PALETTE.put(Blocks.MAGENTA_WOOL.defaultBlockState(), new Color(189, 68, 179));
    BLOCK_PALETTE.put(Blocks.LIGHT_BLUE_WOOL.defaultBlockState(), new Color(58, 175, 217));
    BLOCK_PALETTE.put(Blocks.YELLOW_WOOL.defaultBlockState(), new Color(248, 197, 39));
    BLOCK_PALETTE.put(Blocks.LIME_WOOL.defaultBlockState(), new Color(112, 185, 25));
    BLOCK_PALETTE.put(Blocks.PINK_WOOL.defaultBlockState(), new Color(237, 141, 172));
    BLOCK_PALETTE.put(Blocks.GRAY_WOOL.defaultBlockState(), new Color(62, 68, 71));
    BLOCK_PALETTE.put(Blocks.LIGHT_GRAY_WOOL.defaultBlockState(), new Color(142, 142, 134));
    BLOCK_PALETTE.put(Blocks.CYAN_WOOL.defaultBlockState(), new Color(21, 137, 145));
    BLOCK_PALETTE.put(Blocks.PURPLE_WOOL.defaultBlockState(), new Color(121, 42, 172));
    BLOCK_PALETTE.put(Blocks.BLUE_WOOL.defaultBlockState(), new Color(53, 57, 157));
    BLOCK_PALETTE.put(Blocks.BROWN_WOOL.defaultBlockState(), new Color(114, 71, 40));
    BLOCK_PALETTE.put(Blocks.GREEN_WOOL.defaultBlockState(), new Color(84, 109, 27));
    BLOCK_PALETTE.put(Blocks.RED_WOOL.defaultBlockState(), new Color(160, 39, 34));
    BLOCK_PALETTE.put(Blocks.BLACK_WOOL.defaultBlockState(), new Color(20, 21, 25));

    // Les terres cuites
    BLOCK_PALETTE.put(Blocks.TERRACOTTA.defaultBlockState(), new Color(152, 94, 67));
    BLOCK_PALETTE.put(Blocks.WHITE_TERRACOTTA.defaultBlockState(), new Color(209, 177, 161));
    BLOCK_PALETTE.put(Blocks.ORANGE_TERRACOTTA.defaultBlockState(), new Color(160, 83, 37));
    BLOCK_PALETTE.put(Blocks.MAGENTA_TERRACOTTA.defaultBlockState(), new Color(149, 87, 108));
    BLOCK_PALETTE.put(Blocks.LIGHT_BLUE_TERRACOTTA.defaultBlockState(), new Color(112, 108, 138));
    BLOCK_PALETTE.put(Blocks.YELLOW_TERRACOTTA.defaultBlockState(), new Color(186, 133, 36));
    BLOCK_PALETTE.put(Blocks.LIME_TERRACOTTA.defaultBlockState(), new Color(103, 117, 53));
    BLOCK_PALETTE.put(Blocks.PINK_TERRACOTTA.defaultBlockState(), new Color(160, 77, 78));
    BLOCK_PALETTE.put(Blocks.GRAY_TERRACOTTA.defaultBlockState(), new Color(57, 41, 35));
    BLOCK_PALETTE.put(Blocks.LIGHT_GRAY_TERRACOTTA.defaultBlockState(), new Color(135, 106, 97));
    BLOCK_PALETTE.put(Blocks.CYAN_TERRACOTTA.defaultBlockState(), new Color(87, 92, 92));
    BLOCK_PALETTE.put(Blocks.PURPLE_TERRACOTTA.defaultBlockState(), new Color(118, 70, 86));
    BLOCK_PALETTE.put(Blocks.BLUE_TERRACOTTA.defaultBlockState(), new Color(74, 59, 91));
    BLOCK_PALETTE.put(Blocks.BROWN_TERRACOTTA.defaultBlockState(), new Color(77, 51, 35));
    BLOCK_PALETTE.put(Blocks.GREEN_TERRACOTTA.defaultBlockState(), new Color(76, 82, 42));
    BLOCK_PALETTE.put(Blocks.RED_TERRACOTTA.defaultBlockState(), new Color(143, 61, 46));
    BLOCK_PALETTE.put(Blocks.BLACK_TERRACOTTA.defaultBlockState(), new Color(37, 22, 16));

    // Les planches de bois
    BLOCK_PALETTE.put(Blocks.OAK_PLANKS.defaultBlockState(), new Color(181, 144, 91));
    BLOCK_PALETTE.put(Blocks.SPRUCE_PLANKS.defaultBlockState(), new Color(114, 84, 49));
    BLOCK_PALETTE.put(Blocks.BIRCH_PLANKS.defaultBlockState(), new Color(214, 201, 145));
    BLOCK_PALETTE.put(Blocks.JUNGLE_PLANKS.defaultBlockState(), new Color(176, 130, 97));
    BLOCK_PALETTE.put(Blocks.ACACIA_PLANKS.defaultBlockState(), new Color(198, 99, 49));
    BLOCK_PALETTE.put(Blocks.DARK_OAK_PLANKS.defaultBlockState(), new Color(66, 42, 19));
    BLOCK_PALETTE.put(Blocks.MANGROVE_PLANKS.defaultBlockState(), new Color(113, 40, 40));
    BLOCK_PALETTE.put(Blocks.CHERRY_PLANKS.defaultBlockState(), new Color(234, 183, 179));
    BLOCK_PALETTE.put(Blocks.BAMBOO_PLANKS.defaultBlockState(), new Color(210, 178, 99));
    BLOCK_PALETTE.put(Blocks.CRIMSON_PLANKS.defaultBlockState(), new Color(95, 43, 75));
    BLOCK_PALETTE.put(Blocks.WARPED_PLANKS.defaultBlockState(), new Color(40, 107, 103));

    // Les minéraux et métaux
    BLOCK_PALETTE.put(Blocks.IRON_BLOCK.defaultBlockState(), new Color(220, 220, 220));
    BLOCK_PALETTE.put(Blocks.GOLD_BLOCK.defaultBlockState(), new Color(247, 226, 87));
    BLOCK_PALETTE.put(Blocks.DIAMOND_BLOCK.defaultBlockState(), new Color(107, 239, 218));
    BLOCK_PALETTE.put(Blocks.EMERALD_BLOCK.defaultBlockState(), new Color(47, 219, 115));
    BLOCK_PALETTE.put(Blocks.LAPIS_BLOCK.defaultBlockState(), new Color(32, 85, 158));
    BLOCK_PALETTE.put(Blocks.COAL_BLOCK.defaultBlockState(), new Color(19, 19, 19));
    BLOCK_PALETTE.put(Blocks.NETHERITE_BLOCK.defaultBlockState(), new Color(53, 50, 53));
    BLOCK_PALETTE.put(Blocks.RAW_IRON_BLOCK.defaultBlockState(), new Color(153, 118, 93));
    BLOCK_PALETTE.put(Blocks.RAW_GOLD_BLOCK.defaultBlockState(), new Color(235, 189, 52));
    BLOCK_PALETTE.put(Blocks.RAW_COPPER_BLOCK.defaultBlockState(), new Color(175, 99, 69));

    // Les cuivres
    BLOCK_PALETTE.put(Blocks.COPPER_BLOCK.defaultBlockState(), new Color(195, 114, 85));
    BLOCK_PALETTE.put(Blocks.EXPOSED_COPPER.defaultBlockState(), new Color(157, 131, 107));
    BLOCK_PALETTE.put(Blocks.WEATHERED_COPPER.defaultBlockState(), new Color(89, 143, 110));
    BLOCK_PALETTE.put(Blocks.OXIDIZED_COPPER.defaultBlockState(), new Color(73, 169, 131));
    BLOCK_PALETTE.put(Blocks.CUT_COPPER.defaultBlockState(), new Color(195, 114, 85));

    // Les pierres et roches naturelles
    BLOCK_PALETTE.put(Blocks.STONE.defaultBlockState(), new Color(125, 125, 125));
    BLOCK_PALETTE.put(Blocks.COBBLESTONE.defaultBlockState(), new Color(110, 110, 110));
    BLOCK_PALETTE.put(Blocks.SMOOTH_STONE.defaultBlockState(), new Color(160, 160, 160));
    BLOCK_PALETTE.put(Blocks.ANDESITE.defaultBlockState(), new Color(132, 132, 132));
    BLOCK_PALETTE.put(Blocks.DIORITE.defaultBlockState(), new Color(190, 190, 190));
    BLOCK_PALETTE.put(Blocks.GRANITE.defaultBlockState(), new Color(153, 108, 93));
    BLOCK_PALETTE.put(Blocks.TUFF.defaultBlockState(), new Color(108, 108, 108));
    BLOCK_PALETTE.put(Blocks.DEEPSLATE.defaultBlockState(), new Color(80, 80, 80));
    BLOCK_PALETTE.put(Blocks.COBBLED_DEEPSLATE.defaultBlockState(), new Color(63, 63, 63));
    BLOCK_PALETTE.put(Blocks.CALCITE.defaultBlockState(), new Color(226, 224, 220));
    BLOCK_PALETTE.put(Blocks.DRIPSTONE_BLOCK.defaultBlockState(), new Color(145, 103, 85));

    // Les briques et blocs structurés
    BLOCK_PALETTE.put(Blocks.BRICKS.defaultBlockState(), new Color(150, 95, 80));
    BLOCK_PALETTE.put(Blocks.MUD_BRICKS.defaultBlockState(), new Color(115, 95, 80));
    BLOCK_PALETTE.put(Blocks.PACKED_MUD.defaultBlockState(), new Color(140, 115, 95));
    BLOCK_PALETTE.put(Blocks.NETHER_BRICKS.defaultBlockState(), new Color(45, 20, 25));
    BLOCK_PALETTE.put(Blocks.RED_NETHER_BRICKS.defaultBlockState(), new Color(90, 15, 15));
    BLOCK_PALETTE.put(Blocks.BLACKSTONE.defaultBlockState(), new Color(42, 38, 45));
    BLOCK_PALETTE.put(Blocks.PURPUR_BLOCK.defaultBlockState(), new Color(174, 125, 174));
    BLOCK_PALETTE.put(Blocks.END_STONE.defaultBlockState(), new Color(221, 223, 165));
    BLOCK_PALETTE.put(Blocks.END_STONE_BRICKS.defaultBlockState(), new Color(222, 224, 168));
    BLOCK_PALETTE.put(Blocks.PRISMARINE.defaultBlockState(), new Color(99, 159, 148));
    BLOCK_PALETTE.put(Blocks.DARK_PRISMARINE.defaultBlockState(), new Color(52, 75, 64));
    BLOCK_PALETTE.put(Blocks.PRISMARINE_BRICKS.defaultBlockState(), new Color(97, 185, 158));
  }

  // Algorithme de tramage Floyd-Steinberg
  // Cette fonction transforme l'image entière en appliquant une diffusion d'erreur
  public static BlockState[][] convertImageWithDithering(BufferedImage image) {
    int width = image.getWidth();
    int height = image.getHeight();
    BlockState[][] resultBlocks = new BlockState[width][height];

    // Tableau temporaire pour stocker les couleurs modifiées avec les erreurs RVB
    Color[][] mutablePixels = new Color[width][height];
    for (int x = 0; x < width; x++) {
      for (int y = 0; y < height; y++) {
        mutablePixels[x][y] = new Color(image.getRGB(x, y));
      }
    }

    for (int y = 0; y < height; y++) {
      for (int x = 0; x < width; x++) {
        Color oldColor = mutablePixels[x][y];

        // Trouver le bloc le plus proche de la couleur actuelle
        Map.Entry<BlockState, Color> bestMatch = findClosestColorEntry(oldColor);
        resultBlocks[x][y] = bestMatch.getKey();
        Color newColor = bestMatch.getValue();

        // Calcul de l'erreur (différence entre la couleur voulue et la couleur réelle du bloc)
        int errR = oldColor.getRed() - newColor.getRed();
        int errG = oldColor.getGreen() - newColor.getGreen();
        int errB = oldColor.getBlue() - newColor.getBlue();

        // Diffusion de l'erreur sur les pixels voisins (Floyd-Steinberg)
        // Pixel de droite (7/16)
        if (x + 1 < width) {
          mutablePixels[x + 1][y] = addError(mutablePixels[x + 1][y], errR, errG, errB, 7.0 / 16.0);
        }
        // Pixel en bas à gauche (3/16)
        if (x - 1 >= 0 && y + 1 < height) {
          mutablePixels[x - 1][y + 1] =
              addError(mutablePixels[x - 1][y + 1], errR, errG, errB, 3.0 / 16.0);
        }
        // Pixel en bas (5/16)
        if (y + 1 < height) {
          mutablePixels[x][y + 1] = addError(mutablePixels[x][y + 1], errR, errG, errB, 5.0 / 16.0);
        }
        // Pixel en bas à droite (1/16)
        if (x + 1 < width && y + 1 < height) {
          mutablePixels[x + 1][y + 1] =
              addError(mutablePixels[x + 1][y + 1], errR, errG, errB, 1.0 / 16.0);
        }
      }
    }

    return resultBlocks;
  }

  // Algorithme pixel par pixel
  public static BlockState[][] convertImagePixelByPixel(BufferedImage image) {
    int width = image.getWidth();
    int height = image.getHeight();
    BlockState[][] resultBlocks = new BlockState[width][height];
    for (int x = 0; x < width; x++) {
      for (int y = 0; y < height; y++) {
        Color c = new Color(image.getRGB(x, y));
        resultBlocks[x][y] = findClosestColorEntry(c).getKey();
      }
    }
    return resultBlocks;
  }

  private static Map.Entry<BlockState, Color> findClosestColorEntry(Color targetColor) {
    Map.Entry<BlockState, Color> closest = null;
    double minDistance = Double.MAX_VALUE;

    for (Map.Entry<BlockState, Color> entry : BLOCK_PALETTE.entrySet()) {
      Color blockColor = entry.getValue();
      double rDiff = targetColor.getRed() - blockColor.getRed();
      double gDiff = targetColor.getGreen() - blockColor.getGreen();
      double bDiff = targetColor.getBlue() - blockColor.getBlue();
      double distance = Math.sqrt((rDiff * rDiff) + (gDiff * gDiff) + (bDiff * bDiff));

      if (distance < minDistance) {
        minDistance = distance;
        closest = entry;
      }
    }
    return closest;
  }

  private static Color addError(Color c, int errR, int errG, int errB, double weight) {
    int r = clamp(c.getRed() + (int) (errR * weight));
    int g = clamp(c.getGreen() + (int) (errG * weight));
    int b = clamp(c.getBlue() + (int) (errB * weight));
    return new Color(r, g, b);
  }

  private static int clamp(int value) {
    return Math.max(0, Math.min(255, value));
  }

  // Récupérer la couleur pour l'affichage
  public static Color getColor(BlockState state) {
    return BLOCK_PALETTE.getOrDefault(state, Color.BLACK);
  }
}
