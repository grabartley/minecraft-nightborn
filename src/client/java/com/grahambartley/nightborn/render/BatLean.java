package com.grahambartley.nightborn.render;

import com.grahambartley.nightborn.batform.BatFlightModel;

public final class BatLean {

  public static final String CLIP = "lean";
  public static final String VARIABLE = "variable.bat_lean";
  static final double SMOOTHING = 0.25;
  static final int STALE_TICKS = 20;

  private double speed;
  private long lastTick = Long.MIN_VALUE / 2;

  public double observe(final long tick, final boolean aloft, final double horizontalSpeed) {
    if (tick != lastTick) {
      final double sample = aloft ? Math.max(0.0, horizontalSpeed) : 0.0;
      speed = tick - lastTick > STALE_TICKS ? sample : speed + (sample - speed) * SMOOTHING;
      lastTick = tick;
    }
    return lean();
  }

  double lean() {
    return Math.min(1.0, speed / BatFlightModel.SPRINT_SPEED);
  }
}
