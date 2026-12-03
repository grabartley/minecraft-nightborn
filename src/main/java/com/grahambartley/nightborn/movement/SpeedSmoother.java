package com.grahambartley.nightborn.movement;

import net.minecraft.entity.Entity;

public final class SpeedSmoother {

  public enum Sample {
    REPEAT,
    FRESH,
    SMOOTHED
  }

  public static final double SMOOTHING = 0.25;
  public static final int STALE_TICKS = 20;

  private double speed;
  private long lastTick = Long.MIN_VALUE / 2;

  public static double horizontalSpeed(final Entity entity) {
    return Math.hypot(entity.getX() - entity.prevX, entity.getZ() - entity.prevZ);
  }

  public Sample observe(final long tick, final double sample) {
    if (tick == lastTick) {
      return Sample.REPEAT;
    }
    final double clamped = Math.max(0.0, sample);
    final boolean stale = tick - lastTick > STALE_TICKS;
    speed = stale ? clamped : speed + (clamped - speed) * SMOOTHING;
    lastTick = tick;
    return stale ? Sample.FRESH : Sample.SMOOTHED;
  }

  public double speed() {
    return speed;
  }
}
