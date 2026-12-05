package com.grahambartley.nightborn.gun;

public final class BallFlight {

  public static final float SPEED = 5.0F;

  private BallFlight() {}

  public static double damage(
      final double travelled, final int damage, final int trueBlocks, final int spentBlocks) {
    if (travelled <= trueBlocks) {
      return damage;
    }
    if (travelled >= spentBlocks) {
      return 0.0;
    }
    return damage * (spentBlocks - travelled) / (spentBlocks - trueBlocks);
  }

  public static boolean spent(final double travelled, final int spentBlocks) {
    return travelled >= spentBlocks;
  }

  static final double ROUNDING = 1.0E-4;

  public static double perSpeed(final double damage, final double speed) {
    final double kept = Math.max(0.0, damage - ROUNDING);
    return speed > 0.0 ? kept / speed : kept;
  }
}
