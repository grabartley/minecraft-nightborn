package com.grahambartley.nightborn.trick;

public final class DurabilityShare {

  private DurabilityShare() {}

  public static int carry(final int damage, final int fromMax, final int toMax) {
    if (fromMax <= 0 || toMax <= 0) {
      return 0;
    }
    final double worn = Math.clamp((double) damage / fromMax, 0.0, 1.0);
    return Math.clamp((int) Math.round(worn * toMax), 0, toMax - 1);
  }
}
