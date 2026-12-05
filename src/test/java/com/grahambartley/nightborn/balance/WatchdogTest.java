package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WatchdogTest {

  private static final Watchdog THIRTY = Watchdog.of(1_800_000L);

  @ParameterizedTest(name = "{0} ms, {1} ticks idle, {2} stray shots: {3}")
  @CsvSource(
      delimiter = '|',
      value = {
        "60000 | 100 | 0 | ''",
        "1800000 | 0 | 0 | ''",
        "1800001 | 0 | 0 | the run passed its 1800 second limit with 10 of 100 rounds done",
        "60000 | 7200 | 0 | ''",
        "60000 | 7201 | 0 | no round finished for 7201 ticks, with 10 of 100 rounds done",
        "60000 | 0 | 50 | ''",
        "60000 | 0 | 51 | 51 projectiles outlived the rounds that fired them, over the cap of 50"
      })
  @DisplayName(
      "a run stops past its time limit, when rounds stall, or when shots outlive their rounds")
  void stop(final long elapsed, final long idle, final int stray, final String reason) {
    assertEquals(
        reason, THIRTY.stop(new Watchdog.Reading(elapsed, idle, stray, 10, 100)).orElse(""));
  }

  @ParameterizedTest(name = "{0} ms -> {1} ms, stall after {2} ticks")
  @CsvSource({"1800000, 1800000, 7200", "280000, 280000, 7200", "0, 0, 7200", "-5, 0, 7200"})
  @DisplayName("the time limit is never negative and a stall is two 3 minute rounds")
  void limits(final long given, final long millis, final long stall) {
    final Watchdog watchdog = Watchdog.of(given);
    assertEquals(millis, watchdog.limitMillis());
    assertEquals(stall, watchdog.stallTicks());
  }

  @ParameterizedTest(name = "started at {0}, {1} minutes -> deadline {2}")
  @CsvSource({"0, 5, 280000", "1000, 5, 281000", "0, 1, 40000"})
  @DisplayName("a run must end its time limit after its server started, less time to wrap up")
  void deadline(final long start, final long minutes, final long deadline) {
    assertEquals(deadline, Watchdog.deadline(start, minutes));
  }
}
