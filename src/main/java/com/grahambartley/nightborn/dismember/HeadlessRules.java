package com.grahambartley.nightborn.dismember;

public final class HeadlessRules {

  public static final double VOICE_RANGE = 32.0;

  private HeadlessRules() {}

  public static boolean headless(final BodyState body) {
    return body.missing(BodyPart.HEAD);
  }

  public static double downedShare(final boolean beheaded, final int beheadedPercent) {
    return beheaded ? beheadedPercent / 100.0 : 1.0;
  }

  public static boolean hears(
      final double distanceSquared, final int range, final boolean quiet, final boolean struckBy) {
    return distanceSquared <= (double) range * range && (struckBy || !quiet);
  }

  public static boolean overhears(final double distanceSquared) {
    return distanceSquared <= VOICE_RANGE * VOICE_RANGE;
  }
}
