package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.network.CastPayload;
import com.grahambartley.nightborn.trick.TrickComponents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.network.ClientPlayerEntity;

public final class CastAttack {

  private CastAttack() {}

  public static boolean takes(final ClientPlayerEntity player) {
    if (player.isSpectator() || !TrickComponents.casts(player.getMainHandStack())) {
      return false;
    }
    if (!player.getItemCooldownManager().isCoolingDown(player.getMainHandStack().getItem())
        && ClientPlayNetworking.canSend(CastPayload.ID)) {
      ClientPlayNetworking.send(CastPayload.INSTANCE);
    }
    return true;
  }
}
