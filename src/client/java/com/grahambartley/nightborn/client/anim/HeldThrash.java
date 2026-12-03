package com.grahambartley.nightborn.client.anim;

import net.minecraft.util.math.MathHelper;

public final class HeldThrash {

  static final float TWITCH = 0.12F;
  static final float LEAST_KICK = 0.35F;
  static final float MULTIPLIER = 0.4F;

  private HeldThrash() {}

  public static float speed(final boolean struggles, final float struggle) {
    if (!struggles) {
      return TWITCH;
    }
    return LEAST_KICK + (1.0F - LEAST_KICK) * MathHelper.clamp(struggle, 0.0F, 1.0F);
  }
}
