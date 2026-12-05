package com.grahambartley.nightborn.trick;

public final class CastRules {

  public enum Start {
    NOT_A_CAST,
    START,
    REFUSE
  }

  public enum Hit {
    PLAIN,
    BIND
  }

  private CastRules() {}

  public static Start start(
      final boolean castsNow,
      final boolean winding,
      final boolean refused,
      final boolean busy,
      final boolean cooling) {
    if (!castsNow || winding) {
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

  public static boolean castsInsteadOfBlow(
      final boolean inBlowReach, final boolean casting, final boolean cooling) {
    return inBlowReach && !casting && !cooling;
  }

  public static boolean opensLong(final boolean casts, final boolean cooling) {
    return !casts || !cooling;
  }

  public static Hit hit(final boolean vampire, final boolean touches) {
    return vampire && touches ? Hit.BIND : Hit.PLAIN;
  }
}
