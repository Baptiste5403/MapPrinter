package com.mapprinter;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;

public class PrintCommandGenerator {

  public static List<PrintCommand> generateBuildCommands(
      BlockState[][] activeGrid,
      int totalMapsX,
      int totalMapsY,
      int baseWorldStartX,
      int baseWorldStartZ) {

    List<PrintCommand> commands = new ArrayList<>();
    if (activeGrid == null)
      return commands;

    int buildY = 319;

    for (int cy = 0; cy < totalMapsY; cy++) {
      for (int cx = 0; cx < totalMapsX; cx++) {
        int tileWorldX = baseWorldStartX + (cx * 128);
        int tileWorldZ = baseWorldStartZ + (cy * 128);
        int imgStartX = cx * 128;
        int imgStartY = cy * 128;

        for (int z = 0; z < 128; z++) {
          BlockState currentLineBlock = null;
          int lineStartX = 0;

          for (int x = 0; x < 128; x++) {
            BlockState targetBlock = activeGrid[imgStartX + x][imgStartY + z];

            if (targetBlock != currentLineBlock) {
              if (currentLineBlock != null) {
                String blockName = BuiltInRegistries.BLOCK.getKey(currentLineBlock.getBlock()).toString();
                if (lineStartX == x - 1) {
                  int posX = tileWorldX + lineStartX;
                  int posZ = tileWorldZ + z;
                  commands.add(
                      new PrintCommand(
                          "setblock " + posX + " " + buildY + " " + posZ + " " + blockName,
                          posX,
                          posZ,
                          posX,
                          posZ));
                } else {
                  int startX = tileWorldX + lineStartX;
                  int endX = tileWorldX + x - 1;
                  int posZ = tileWorldZ + z;
                  commands.add(
                      new PrintCommand(
                          "fill "
                              + startX
                              + " "
                              + buildY
                              + " "
                              + posZ
                              + " "
                              + endX
                              + " "
                              + buildY
                              + " "
                              + posZ
                              + " "
                              + blockName,
                          startX,
                          posZ,
                          endX,
                          posZ));
                }
              }
              currentLineBlock = targetBlock;
              lineStartX = x;
            }
          }
          if (currentLineBlock != null) {
            String blockName = BuiltInRegistries.BLOCK.getKey(currentLineBlock.getBlock()).toString();
            int startX = tileWorldX + lineStartX;
            int endX = tileWorldX + 127;
            int posZ = tileWorldZ + z;
            commands.add(
                new PrintCommand(
                    "fill "
                        + startX
                        + " "
                        + buildY
                        + " "
                        + posZ
                        + " "
                        + endX
                        + " "
                        + buildY
                        + " "
                        + posZ
                        + " "
                        + blockName,
                    startX,
                    posZ,
                    endX,
                    posZ));
          }
        }
      }
    }

    return commands;
  }

  public static List<PrintCommand> generateClearCommands(
      int totalMapsX, int totalMapsY, int baseWorldStartX, int baseWorldStartZ) {

    List<PrintCommand> commands = new ArrayList<>();

    for (int cy = 0; cy < totalMapsY; cy++) {
      for (int cx = 0; cx < totalMapsX; cx++) {
        int tileWorldX = baseWorldStartX + (cx * 128);
        int tileWorldZ = baseWorldStartZ + (cy * 128);
        commands.add(
            new PrintCommand(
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
                    + " air",
                tileWorldX,
                tileWorldZ,
                tileWorldX + 127,
                tileWorldZ + 127));
      }
    }

    return commands;
  }
}