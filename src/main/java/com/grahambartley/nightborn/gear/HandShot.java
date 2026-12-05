package com.grahambartley.nightborn.gear;

import com.grahambartley.nightborn.mob.brain.Sharpness;

public final class HandShot {

  public static final float SPEED = 3.15F;
  static final double FALL_GRAVITY = 0.2;
  static final float KEEN_SPREAD = 1.0F;
  static final float CLUMSY_SPREAD = 6.0F;
  static final int TICKS_A_SECOND = 20;

  private HandShot() {}

  public static double baseDamage(final int damage, final float speed) {
    return speed > 0.0F ? damage / (double) speed : damage;
  }

  public static double gravity(final double travelled, final int trueBlocks) {
    return travelled <= trueBlocks ? 0.0 : FALL_GRAVITY;
  }

  public static int pullTicks(final float chargeSeconds) {
    return Math.max(0, (int) Math.floor(chargeSeconds * TICKS_A_SECOND));
  }

  public static float seconds(final int ticks) {
    return ticks / (float) TICKS_A_SECOND;
  }

  public static float spread(final float blur) {
    final float share = Math.clamp(blur / Sharpness.MOST_BLUR, 0.0F, 1.0F);
    return KEEN_SPREAD + share * (CLUMSY_SPREAD - KEEN_SPREAD);
  }

  public static String clip(final String action, final boolean rightArm) {
    return "hand_crossbow_" + action + (rightArm ? "_right" : "_left");
  }

  public static boolean interrupts(
      final boolean blocked,
      final boolean handShot,
      final boolean vampire,
      final boolean windingUp) {
    return !blocked && handShot && vampire && windingUp;
  }

  public static boolean breaksReload(
      final boolean reloadingHandCrossbow, final boolean attacksWithReloadingHand) {
    return reloadingHandCrossbow && !attacksWithReloadingHand;
  }
}
