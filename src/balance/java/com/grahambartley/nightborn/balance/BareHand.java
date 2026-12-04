package com.grahambartley.nightborn.balance;

import java.util.List;
import java.util.OptionalInt;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

public final class BareHand {

  private BareHand() {}

  public static OptionalInt emptySlot(final List<ItemStack> hotbar, final int selected) {
    if (selected >= 0 && selected < hotbar.size() && hotbar.get(selected).isEmpty()) {
      return OptionalInt.of(selected);
    }
    for (int slot = 0; slot < hotbar.size(); slot++) {
      if (hotbar.get(slot).isEmpty()) {
        return OptionalInt.of(slot);
      }
    }
    return OptionalInt.empty();
  }

  public static void free(final ServerPlayerEntity player) {
    final PlayerInventory inventory = player.getInventory();
    emptySlot(
            inventory.main.subList(0, PlayerInventory.getHotbarSize()), inventory.selectedSlot)
        .ifPresent(slot -> inventory.selectedSlot = slot);
  }
}
