package com.grahambartley.nightborn.client;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.entity.player.PlayerEntity;

public final class PlayerSkin {

  private PlayerSkin() {}

  public static boolean slim(final PlayerEntity player) {
    return player instanceof AbstractClientPlayerEntity client
        && client.getSkinTextures().model() == SkinTextures.Model.SLIM;
  }
}
