package com.grahambartley.nightborn.client.moment;

import net.minecraft.util.math.MathHelper;

public final class SparkLife {

  static final float FADE_IN = 0.12F;
  static final float FADE_OUT = 0.35F;
  static final float SMALLEST = 0.55F;

  private SparkLife() {}

  public static float alpha(final float age, final int maxAge) {
    final float t = fraction(age, maxAge);
    return MathHelper.clamp(Math.min(t / FADE_IN, (1.0F - t) / FADE_OUT), 0.0F, 1.0F);
  }

  public static float scale(final float age, final int maxAge) {
    return MathHelper.lerp(fraction(age, maxAge), 1.0F, SMALLEST);
  }

  static float fraction(final float age, final int maxAge) {
    return maxAge <= 0 ? 1.0F : MathHelper.clamp(age / maxAge, 0.0F, 1.0F);
  }
}
