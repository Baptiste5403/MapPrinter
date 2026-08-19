package com.mapprinter;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;

public class AutoMapHandler {
  private int autoMapCurrentIndex = 0;
  private int autoMapTotalCount = 0;
  private int autoMapTickDelay = 0;
  private int autoMapSubStep = 0;

  private int totalMapsX = 0;
  private int baseWorldStartX = 0;
  private int baseWorldStartZ = 0;

  public void start(
      Minecraft client,
      int totalMapsX,
      int totalMapsY,
      int baseWorldStartX,
      int baseWorldStartZ) {

    this.totalMapsX = totalMapsX;
    this.baseWorldStartX = baseWorldStartX;
    this.baseWorldStartZ = baseWorldStartZ;

    this.autoMapCurrentIndex = 0;
    this.autoMapTotalCount = totalMapsX * totalMapsY;
    this.autoMapSubStep = 0;
    this.autoMapTickDelay = 20;

    if (client.player != null && client.player.connection != null) {
      // Vider l'inventaire du joueur
      client.player.connection.sendCommand("clear @s");

      // Donner la table de cartographie, les cadres, les vitres et les cartes vierges
      client.player.connection.sendCommand("give @s cartography_table");
      client.player.connection.sendCommand("give @s item_frame " + autoMapTotalCount);
      client.player.connection.sendCommand("give @s glass_pane " + autoMapTotalCount);
      client.player.connection.sendCommand("give @s map " + autoMapTotalCount);
    }
  }

  public void reset() {
    autoMapCurrentIndex = 0;
    autoMapTotalCount = 0;
    autoMapTickDelay = 0;
    autoMapSubStep = 0;
  }

  public boolean handleTick(Minecraft client) {
    if (client.player == null || client.player.connection == null)
      return false;

    if (autoMapTickDelay > 0) {
      autoMapTickDelay--;
      return false;
    }

    if (autoMapCurrentIndex >= autoMapTotalCount) {
      InventoryHelper.setSelectedHotbarSlot(client, 0);
      client.player.displayClientMessage(Component.translatable("mapprinter.print.finished"), false);
      return true;
    }

    int cx = autoMapCurrentIndex % totalMapsX;
    int cy = autoMapCurrentIndex / totalMapsX;
    int centerX = baseWorldStartX + (cx * 128) + 64;
    int centerZ = baseWorldStartZ + (cy * 128) + 64;
    int tpY = 320;

    if (autoMapSubStep == 0) {
      // Téléportation au centre du chunk de la partie de l'image
      client.player.connection.sendCommand("tp @s " + centerX + " " + tpY + " " + centerZ + " 0 90");
      client.player.displayClientMessage(
          Component.translatable(
              "mapprinter.print.auto_mapping", (autoMapCurrentIndex + 1), autoMapTotalCount)
              .withStyle(ChatFormatting.GREEN),
          false);
      InventoryHelper.setSelectedHotbarSlot(client, 3);
      autoMapSubStep = 1;
      autoMapTickDelay = 30;
    } else if (autoMapSubStep == 1) {
      InventoryHelper.setSelectedHotbarSlot(client, 3);
      if (client.gameMode != null) {
        client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
        client.player.swing(InteractionHand.MAIN_HAND);
      }
      autoMapSubStep = 2;
      autoMapTickDelay = 15;
    } else if (autoMapSubStep == 2) {
      InventoryHelper.setSelectedHotbarSlot(client, 4);
      autoMapSubStep = 3;
      autoMapTickDelay = 40;
    } else if (autoMapSubStep == 3) {
      client.player.connection
          .sendCommand("item replace entity @s container." + (9 + autoMapCurrentIndex) + " from entity @s container.4");
      client.player.connection.sendCommand("item replace entity @s container.4 with air");
      autoMapSubStep = 0;
      autoMapCurrentIndex++;
      autoMapTickDelay = 15;
    }

    return false;
  }
}