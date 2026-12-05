package com.grahambartley.nightborn.guild;

public final class OpenWindow {

  private OpenWindow() {}

  public static boolean opens(
      final int waitTicks,
      final boolean toolReady,
      final boolean targetHeld,
      final boolean targetDown,
      final double distance,
      final float within,
      final boolean spent) {
    return near(waitTicks, targetHeld, targetDown, distance, within) && toolReady && !spent;
  }

  public static boolean holds(
      final int ticks,
      final int waitTicks,
      final boolean toolReady,
      final boolean targetHeld,
      final boolean targetDown) {
    return ticks < waitTicks && toolReady && !targetHeld && !targetDown;
  }

  public static boolean spentAfter(final int ticks, final int waitTicks) {
    return ticks >= waitTicks;
  }

  public static boolean near(
      final int waitTicks,
      final boolean targetHeld,
      final boolean targetDown,
      final double distance,
      final float within) {
    return waitTicks > 0 && !targetHeld && !targetDown && distance <= within;
  }

  public static boolean spentWhileNear(
      final boolean spent, final double distance, final float within) {
    return spent && distance <= within;
  }

  public static boolean stillSpent(
      final boolean spent, final boolean toolReady, final double distance, final float within) {
    return spent && toolReady && distance <= within;
  }
}
