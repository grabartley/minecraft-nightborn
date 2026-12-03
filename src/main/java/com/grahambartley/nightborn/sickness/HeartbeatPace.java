package com.grahambartley.nightborn.sickness;

public final class HeartbeatPace {

  static final int SLOWEST_TICKS = 30;
  static final int FASTEST_TICKS = 12;

  private HeartbeatPace() {}

  public static int interval(final int ticksLeft, final int stageTicks) {
    if (stageTicks <= 0) {
      return FASTEST_TICKS;
    }
    final double left = Math.max(0.0, Math.min(1.0, (double) ticksLeft / stageTicks));
    return (int) Math.round(FASTEST_TICKS + (SLOWEST_TICKS - FASTEST_TICKS) * left);
  }

  public static boolean due(final long lastBeat, final long now, final int interval) {
    return now < lastBeat || now - lastBeat >= interval;
  }
}
