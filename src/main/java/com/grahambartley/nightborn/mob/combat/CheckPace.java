package com.grahambartley.nightborn.mob.combat;

public final class CheckPace {

  public static final int TICKS = 10;

  private CheckPace() {}

  public static long next(final long now) {
    return now + TICKS;
  }
}
