package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.trick.TrickComponents;
import com.grahambartley.nightborn.trick.TrickForm;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class FormCooldown {

  @Nullable private static Item heldItem;
  @Nullable private static TrickForm heldForm;
  private static int heldSlot = -1;

  private FormCooldown() {}

  public static void register() {
    ClientTickEvents.END_CLIENT_TICK.register(FormCooldown::tick);
  }

  static boolean resets(
      final boolean sameSlot,
      final boolean sameItem,
      @Nullable final TrickForm before,
      @Nullable final TrickForm now) {
    return sameSlot && sameItem && before != null && now != null && before != now;
  }

  private static void tick(final MinecraftClient client) {
    if (client.player == null) {
      heldItem = null;
      heldForm = null;
      heldSlot = -1;
      return;
    }
    final ItemStack held = client.player.getMainHandStack();
    final TrickForm form = held.get(TrickComponents.FORM);
    final int slot = client.player.getInventory().selectedSlot;
    if (resets(slot == heldSlot, held.getItem() == heldItem, heldForm, form)) {
      client.player.resetLastAttackedTicks();
    }
    heldItem = held.getItem();
    heldForm = form;
    heldSlot = slot;
  }
}
