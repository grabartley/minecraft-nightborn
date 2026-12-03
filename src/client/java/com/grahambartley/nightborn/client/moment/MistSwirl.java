package com.grahambartley.nightborn.client.moment;

import net.minecraft.util.math.MathHelper;

public final class MistSwirl {

  static final float TURN_PER_TICK = 0.18F;
  static final float SPREAD = 0.6F;

  private MistSwirl() {}

  public static float radius(final float startRadius, final float age, final int maxAge) {
    return startRadius * (1.0F + SPREAD * SparkLife.fraction(age, maxAge));
  }

  public static float angle(final float phase, final float age) {
    return phase + TURN_PER_TICK * age;
  }

  public static double offsetX(final float radius, final float angle) {
    return radius * MathHelper.cos(angle);
  }

  public static double offsetZ(final float radius, final float angle) {
    return radius * MathHelper.sin(angle);
  }
}
