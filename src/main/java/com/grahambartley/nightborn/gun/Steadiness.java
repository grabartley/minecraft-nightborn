package com.grahambartley.nightborn.gun;

public final class Steadiness {

  static final double STEADY_HAND_SHARE = 0.25;
  static final double STILL_SPEED = 0.01;

  private Steadiness() {}

  public static boolean shaken(
      final double horizontalSpeed,
      final boolean onGround,
      final int ticksSinceHurt,
      final int shakenTicks) {
    return horizontalSpeed > STILL_SPEED || !onGround || ticksSinceHurt < shakenTicks;
  }

  public static double shakenShare(final long ticksStill, final int settleTicks) {
    if (ticksStill <= 0) {
      return 1.0;
    }
    return settleTicks <= 0 ? 0.0 : Math.max(0.0, 1.0 - ticksStill / (double) settleTicks);
  }

  public static float spread(
      final int steady, final int shaken, final double shakenShare, final int steadyHand) {
    final double kept = Math.max(0.0, 1.0 - STEADY_HAND_SHARE * Math.max(0, steadyHand));
    return (float) (steady + (shaken - steady) * Math.clamp(shakenShare, 0.0, 1.0) * kept);
  }
}
