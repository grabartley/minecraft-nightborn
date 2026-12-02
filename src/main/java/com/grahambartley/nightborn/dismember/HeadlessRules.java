package com.grahambartley.nightborn.dismember;

public final class HeadlessRules {

  private HeadlessRules() {}

  public static boolean headless(final BodyState body) {
    return body.missing(BodyPart.HEAD);
  }

  public static boolean weakenedAtCap(final boolean downed, final boolean headless) {
    return downed || headless;
  }

  public static double downedShare(final boolean beheaded, final int beheadedPercent) {
    return beheaded ? beheadedPercent / 100.0 : 1.0;
  }

  public static boolean fallsBeheaded(
      final boolean alive, final boolean headless, final boolean vampire) {
    return !alive && headless && !vampire;
  }

  public static boolean hears(
      final double distanceSquared, final int range, final boolean quiet, final boolean struckBy) {
    return distanceSquared <= (double) range * range && (struckBy || !quiet);
  }
}
