package com.mapprinter;

import java.util.Map;
import net.minecraft.world.level.Level;

public class PrintCommand {
  private final String command;
  private final int minX;
  private final int minZ;
  private final int maxX;
  private final int maxZ;

  public PrintCommand(String command, int minX, int minZ, int maxX, int maxZ) {
    this.command = command;
    this.minX = Math.min(minX, maxX);
    this.minZ = Math.min(minZ, maxZ);
    this.maxX = Math.max(minX, maxX);
    this.maxZ = Math.max(minZ, maxZ);
  }

  public String getCommand() {
    return command;
  }

  public boolean isLoaded(Level level) {
    if (level == null)
      return false;
    int minChunkX = minX >> 4;
    int maxChunkX = maxX >> 4;
    int minChunkZ = minZ >> 4;
    int maxChunkZ = maxZ >> 4;

    for (int cx = minChunkX; cx <= maxChunkX; cx++) {
      for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
        if (!level.getChunkSource().hasChunk(cx, cz)) {
          return false;
        }
      }
    }
    return true;
  }

  public boolean isLoaded(Level level, Map<Long, Boolean> chunkCache) {
    if (level == null)
      return false;
    int minChunkX = minX >> 4;
    int maxChunkX = maxX >> 4;
    int minChunkZ = minZ >> 4;
    int maxChunkZ = maxZ >> 4;

    for (int cx = minChunkX; cx <= maxChunkX; cx++) {
      for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
        long key = (((long) cx) << 32) | (cz & 0xFFFFFFFFL);
        Boolean loaded = chunkCache.get(key);
        if (loaded == null) {
          loaded = level.getChunkSource().hasChunk(cx, cz);
          chunkCache.put(key, loaded);
        }
        if (!loaded) {
          return false;
        }
      }
    }
    return true;
  }
}