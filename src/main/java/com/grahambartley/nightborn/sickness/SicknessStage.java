package com.grahambartley.nightborn.sickness;

public record SicknessStage(
    int stage,
    boolean hunger,
    boolean weakness,
    boolean nausea,
    boolean daylightSlowness,
    boolean heartbeat) {

  public static final int TICKS_PER_DAY = 24000;
  public static final int STAGES = 3;

  public static int totalTicks(final int days) {
    return Math.max(1, days) * TICKS_PER_DAY;
  }

  public static int stageTicks(final int days) {
    return totalTicks(days) / STAGES;
  }

  public static int ticksLeft(final int ticksRun, final int days) {
    return Math.max(0, totalTicks(days) - Math.max(0, ticksRun));
  }

  public static SicknessStage of(final int ticksRun, final int days) {
    final int total = totalTicks(days);
    final int left = ticksLeft(ticksRun, days);
    final int stage = Math.min(STAGES, (int) ((long) (total - left) * STAGES / total) + 1);
    return new SicknessStage(stage, stage >= 1, stage >= 2, stage >= 2, stage >= 3, stage >= 3);
  }
}
