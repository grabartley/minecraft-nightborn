package com.grahambartley.nightborn.client.gear;

public final class GunBars {

  public static final int MARKS = 5;
  public static final int BAR_WIDTH = 13;

  private GunBars() {}

  public static int marks(final int powder, final int shotsPerPowder) {
    if (powder <= 0 || shotsPerPowder <= 0) {
      return 0;
    }
    return Math.min(MARKS, (int) Math.ceil(MARKS * powder / (double) shotsPerPowder));
  }

  public static int fouledWidth(final double share) {
    return (int) Math.round(BAR_WIDTH * Math.clamp(share, 0.0, 1.0));
  }
}
