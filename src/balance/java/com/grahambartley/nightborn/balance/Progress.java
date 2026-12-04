package com.grahambartley.nightborn.balance;

import java.util.Locale;

final class Progress {

  static final long EVERY_MILLIS = 30_000L;

  private Progress() {}

  static boolean due(final long sinceLastMillis) {
    return sinceLastMillis >= EVERY_MILLIS;
  }

  static double rate(final int rounds, final long millis) {
    return rounds * 1000.0 / Math.max(1L, millis);
  }

  static double minutesLeft(final int done, final int wanted, final double roundsPerSecond) {
    if (done >= wanted) {
      return 0.0;
    }
    return roundsPerSecond <= 0.0
        ? Double.POSITIVE_INFINITY
        : (wanted - done) / roundsPerSecond / 60.0;
  }

  static String line(
      final int phase,
      final int phases,
      final int done,
      final int wanted,
      final double roundsPerSecond,
      final int entities) {
    final double left = minutesLeft(done, wanted, roundsPerSecond);
    return String.format(
        Locale.ROOT,
        "[balance] phase %d of %d, rounds %d of %d, %.1f rounds a second, %d entities, %s left",
        phase,
        phases,
        done,
        wanted,
        roundsPerSecond,
        entities,
        Double.isInfinite(left) ? "unknown" : String.format(Locale.ROOT, "%.1f minutes", left));
  }
}
