package com.grahambartley.nightborn.fight;

public final class Growth {

  private Growth() {}

  public static double compound(final double base, final int percent, final int steps) {
    return base * Math.pow(1.0 + Math.max(0, percent) / 100.0, Math.max(0, steps));
  }

  public static double rounded(final double base, final int percent, final int steps) {
    return Math.rint(compound(base, percent, steps));
  }
}
