package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WatchdogTest {

  private static final Watchdog THIRTY = Watchdog.of(30);

  @ParameterizedTest(name = "{0} ms, {1} ticks idle, {2} stray shots: {3}")
  @CsvSource(
      delimiter = '|',
      value = {
        "60000 | 100 | 0 | ''",
        "1800000 | 0 | 0 | ''",
        "1800001 | 0 | 0 | the run passed its 30 minute limit with 10 of 100 rounds done",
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

  @ParameterizedTest(name = "{0} minutes -> {1} ms")
  @CsvSource({"30, 1800000", "1, 60000", "0, 60000", "-5, 60000"})
  @DisplayName("the time limit is at least a minute")
  void limit(final long minutes, final long millis) {
    assertEquals(millis, Watchdog.of(minutes).limitMillis());
  }

  @ParameterizedTest(name = "stall after {0} ticks")
  @CsvSource({"7200"})
  @DisplayName("a stall is twice the longest a round may run")
  void stall(final long ticks) {
    assertEquals(ticks, THIRTY.stallTicks());
    assertEquals(2L * RoundRule.TIME_LIMIT_TICKS, THIRTY.stallTicks());
  }
}
