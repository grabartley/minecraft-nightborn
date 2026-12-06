package com.grahambartley.nightborn.censer;

import com.grahambartley.nightborn.network.CenserSwingPayload;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;

public final class CenserFeatures {

  private CenserFeatures() {}

  public static void register() {
    CenserComponents.register();
    CenserEntities.register();
    ServerPlayNetworking.registerGlobalReceiver(
        CenserSwingPayload.ID, (payload, context) -> CenserSwings.blow(context.player(), null));
    UseItemCallback.EVENT.register(
        (player, world, hand) -> {
          final ItemStack held = player.getStackInHand(hand);
          final ItemStack censer =
              player.getStackInHand(hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND);
          if (IncenseRefill.fill(player, censer, held)) {
            return TypedActionResult.success(held, world.isClient());
          }
          return TypedActionResult.pass(held);
        });
  }
}
