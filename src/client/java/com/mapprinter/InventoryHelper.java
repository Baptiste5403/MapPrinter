package com.mapprinter;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import net.minecraft.client.Minecraft;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.inventory.ClickType;

public class InventoryHelper {
  private static Field INVENTORY_SELECTED_FIELD = null;

  public static void shiftClickHotbarSlot(Minecraft client, int hotbarSlot) {
    if (client.player == null || client.gameMode == null || hotbarSlot < 0 || hotbarSlot > 8)
      return;
    int menuSlot = 36 + hotbarSlot;
    client.gameMode.handleInventoryMouseClick(
        client.player.inventoryMenu.containerId,
        menuSlot,
        0,
        ClickType.QUICK_MOVE,
        client.player);
  }

  public static void setSelectedHotbarSlot(Minecraft client, int slot) {
    if (client.player == null || slot < 0 || slot > 8)
      return;
    try {
      if (INVENTORY_SELECTED_FIELD == null) {
        for (Field f : net.minecraft.world.entity.player.Inventory.class.getDeclaredFields()) {
          if (!Modifier.isStatic(f.getModifiers()) && f.getType() == int.class) {
            f.setAccessible(true);
            INVENTORY_SELECTED_FIELD = f;
            break;
          }
        }
      }
      if (INVENTORY_SELECTED_FIELD != null) {
        INVENTORY_SELECTED_FIELD.setInt(client.player.getInventory(), slot);
      }
    } catch (Exception ignored) {
    }
    if (client.player.connection != null)
      client.player.connection.send(new ServerboundSetCarriedItemPacket(slot));
  }

  public static boolean isUnloadedOrFailedMessage(Component message) {
    if (message == null)
      return false;

    if (message.getContents() instanceof TranslatableContents translatable) {
      String key = translatable.getKey();
      if ("argument.pos.unloaded".equals(key)
          || "commands.fill.failed".equals(key)
          || "commands.setblock.failed".equals(key)
          || "commands.clear.failed".equals(key)
          || key.startsWith("commands.clear.failed")) {
        return true;
      }
    }

    String text = message.getString();
    Language lang = Language.getInstance();

    String unloaded = lang.getOrDefault("argument.pos.unloaded");
    if (!unloaded.isEmpty() && text.contains(unloaded))
      return true;

    String fillFailed = lang.getOrDefault("commands.fill.failed");
    if (!fillFailed.isEmpty() && text.contains(fillFailed))
      return true;

    String setblockFailed = lang.getOrDefault("commands.setblock.failed");
    if (!setblockFailed.isEmpty() && text.contains(setblockFailed))
      return true;

    String clearFailed = lang.getOrDefault("commands.clear.failed");
    if (!clearFailed.isEmpty() && text.contains(clearFailed))
      return true;

    return false;
  }
}