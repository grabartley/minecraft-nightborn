package com.grahambartley.nightborn.fight;

public final class WindUp {

  static final float HALF_A_SWING = 0.5F;
  static final int CHARGE_FLIGHT_TICKS = 40;

  private WindUp() {}

  public static boolean windingUp(
      final boolean telling,
      final boolean swinging,
      final float swingProgress,
      final boolean foeInReach,
      final boolean charging,
      final boolean airborne) {
    return telling
        || swinging && swingProgress < HALF_A_SWING && foeInReach
        || charging && airborne;
  }
}
