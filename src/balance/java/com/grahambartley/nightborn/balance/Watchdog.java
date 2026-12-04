package com.grahambartley.nightborn.balance;

import java.util.Locale;
import java.util.Optional;

record Watchdog(long limitMillis, long stallTicks, int strayCap) {

  static final long DEFAULT_MINUTES = 70;
  static final int STRAY_CAP = 50;

  record Reading(
      long elapsedMillis, long ticksSinceRound, int strayShots, int roundsDone, int roundsWanted) {}

  static Watchdog of(final long minutes) {
    return new Watchdog(
        Math.max(1L, minutes) * 60_000L, 2L * RoundRule.TIME_LIMIT_TICKS, STRAY_CAP);
  }

  Optional<String> stop(final Reading reading) {
    if (reading.elapsedMillis() > limitMillis) {
      return Optional.of(
          String.format(
              Locale.ROOT,
              "the run passed its %d minute limit with %d of %d rounds done",
              limitMillis / 60_000L,
              reading.roundsDone(),
              reading.roundsWanted()));
    }
    if (reading.ticksSinceRound() > stallTicks) {
      return Optional.of(
          String.format(
              Locale.ROOT,
              "no round finished for %d ticks, with %d of %d rounds done",
              reading.ticksSinceRound(),
              reading.roundsDone(),
              reading.roundsWanted()));
    }
    if (reading.strayShots() > strayCap) {
      return Optional.of(
          String.format(
              Locale.ROOT,
              "%d projectiles outlived the rounds that fired them, over the cap of %d",
              reading.strayShots(),
              strayCap));
    }
    return Optional.empty();
  }
}
