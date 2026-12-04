package com.grahambartley.nightborn.balance;

import java.util.List;
import java.util.Locale;

final class Progress {

  record Position(int phase, int phases, int roundsDone, int roundsWanted) {}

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
      final Position position,
      final double roundsPerSecond,
      final int entities,
      final int strays,
      final List<String> named,
      final List<String> common) {
    final double left =
        minutesLeft(position.roundsDone(), position.roundsWanted(), roundsPerSecond);
    return String.format(
        Locale.ROOT,
        "[balance] phase %d of %d, rounds %d of %d, %.1f rounds a second, %d entities, %s left,"
            + " %d shots outliving their rounds %s, most common %s",
        position.phase(),
        position.phases(),
        position.roundsDone(),
        position.roundsWanted(),
        roundsPerSecond,
        entities,
        Double.isInfinite(left) ? "unknown" : String.format(Locale.ROOT, "%.1f minutes", left),
        strays,
        named,
        common);
  }
}
