package com.grahambartley.nightborn.trick;

public final class ChangeRules {

  public enum Press {
    START,
    REMEMBER,
    REFUSE
  }

  public enum Remembered {
    WAIT,
    START,
    REFUSE
  }

  public static final double PLAIN_REACH = 3.0;

  private ChangeRules() {}

  public static boolean refused(final boolean held, final boolean downed, final boolean reloading) {
    return held || downed || reloading;
  }

  public static Press press(
      final boolean trickInHand,
      final boolean refused,
      final boolean busy,
      final boolean swinging) {
    if (!trickInHand || refused || busy) {
      return Press.REFUSE;
    }
    return swinging ? Press.REMEMBER : Press.START;
  }

  public static Remembered remembered(
      final long pressedAt,
      final long now,
      final int rememberTicks,
      final boolean swinging,
      final boolean refused) {
    if (refused || now - pressedAt > rememberTicks) {
      return Remembered.REFUSE;
    }
    return swinging ? Remembered.WAIT : Remembered.START;
  }

  public static boolean opens(final boolean drawnLong, final boolean opensLong) {
    return drawnLong || opensLong;
  }

  public static boolean claimsStrike(final float strikeDamage) {
    return strikeDamage > 0.0F;
  }

  public static int paceLeft(final long finishedAt, final long now, final int pace) {
    return (int) Math.max(0L, pace - Math.max(0L, now - finishedAt));
  }

  public static boolean done(final long startedAt, final long now, final int changeTicks) {
    return now - startedAt >= changeTicks;
  }

  public static boolean strikeOpen(
      final long landedAt, final boolean spent, final long now, final int strikeTicks) {
    return !spent && now >= landedAt && now - landedAt <= strikeTicks;
  }

  public static double strikeReach(
      final double reachNow, final double appliedReach, final double strikeReach) {
    return Math.max(0.0, reachNow - appliedReach) + strikeReach;
  }

  public static boolean inReach(final double squaredDistance, final double reach) {
    return squaredDistance < reach * reach;
  }
}
