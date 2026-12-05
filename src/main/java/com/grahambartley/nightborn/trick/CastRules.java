package com.grahambartley.nightborn.trick;

public final class CastRules {

  public enum Start {
    NOT_A_CAST,
    START,
    REFUSE
  }

  public enum Hit {
    PASS,
    PLAIN,
    BIND
  }

  private CastRules() {}

  public static Start start(
      final boolean castsNow, final boolean refused, final boolean busy, final boolean cooling) {
    if (!castsNow) {
      return Start.NOT_A_CAST;
    }
    return refused || busy || cooling ? Start.REFUSE : Start.START;
  }

  public static boolean released(final long startedAt, final long now, final int windupTicks) {
    return now - startedAt >= windupTicks;
  }

  public static boolean spent(final double travelled, final double reach) {
    return travelled >= reach;
  }

  public static boolean opensLong(final boolean casts, final boolean cooling) {
    return !casts || !cooling;
  }

  public static Hit hit(final boolean misted, final boolean vampire, final boolean touches) {
    if (misted) {
      return Hit.PASS;
    }
    return vampire && touches ? Hit.BIND : Hit.PLAIN;
  }
}
