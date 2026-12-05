package com.grahambartley.nightborn.gear;

public final class WeaponStats {

  static final double BARE_HAND = 1.0;
  static final double HAND_SPEED = 4.0;
  static final double TICKS_A_SECOND = 20.0;

  private WeaponStats() {}

  public static double damageModifier(final double damage) {
    return damage - BARE_HAND;
  }

  public static double speedModifier(final int blowTicks) {
    return TICKS_A_SECOND / Math.max(1, blowTicks) - HAND_SPEED;
  }
}
