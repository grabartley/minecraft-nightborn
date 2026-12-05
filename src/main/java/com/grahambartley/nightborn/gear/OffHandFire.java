package com.grahambartley.nightborn.gear;

import net.minecraft.item.ItemStack;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

public final class OffHandFire {

  private OffHandFire() {}

  public static boolean fires(final boolean ranged, final boolean busy, final boolean spectating) {
    return ranged && !busy && !spectating;
  }

  public static void press(final ServerPlayerEntity player) {
    final ItemStack weapon = player.getOffHandStack();
    if (!fires(
        weapon.getItem() instanceof RangedWeaponItem, player.isUsingItem(), player.isSpectator())) {
      return;
    }
    final ActionResult result =
        player.interactionManager.interactItem(
            player, player.getServerWorld(), weapon, Hand.OFF_HAND);
    if (result.shouldSwingHand()) {
      player.swingHand(Hand.OFF_HAND, true);
    }
  }
}
