package com.grahambartley.nightborn.gun;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;

public final class GunFeatures {

  private GunFeatures() {}

  public static void register() {
    GunComponents.register();
    GunBlocks.register();
    GunEntities.register();
    GunItems.register();
    UseItemCallback.EVENT.register(
        (player, world, hand) -> {
          final ItemStack held = player.getStackInHand(hand);
          final ItemStack gun =
              player.getStackInHand(hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND);
          if (held.isOf(Items.GUNPOWDER)
              && gun.getItem() instanceof PistolItem
              && Powder.fill(player, gun, held)) {
            return TypedActionResult.success(held, world.isClient());
          }
          return TypedActionResult.pass(held);
        });
  }
}
