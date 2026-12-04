package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ProgressTest {

  @ParameterizedTest(name = "{0} ms since the last line: due {1}")
  @CsvSource({"0, false", "29999, false", "30000, true", "90000, true"})
  @DisplayName("a progress line prints every 30 seconds")
  void due(final long since, final boolean due) {
    assertEquals(due, Progress.due(since));
  }

  @ParameterizedTest(name = "{0} rounds in {1} ms: {2} a second")
  @CsvSource({"300, 30000, 10.0", "0, 30000, 0.0", "15, 30000, 0.5", "4, 0, 4000.0"})
  @DisplayName("the rate is rounds a second, never dividing by zero")
  void rate(final int rounds, final long millis, final double perSecond) {
    assertEquals(perSecond, Progress.rate(rounds, millis), 1.0E-9);
  }

  @ParameterizedTest(name = "{0} of {1} at {2} a second: {3} minutes")
  @CsvSource({
    "0, 600, 10.0, 1.0",
    "300, 600, 5.0, 1.0",
    "600, 600, 0.0, 0.0",
    "700, 600, 1.0, 0.0"
  })
  @DisplayName("the time left is the rounds left at the latest rate")
  void minutesLeft(final int done, final int wanted, final double rate, final double minutes) {
    assertEquals(minutes, Progress.minutesLeft(done, wanted, rate), 1.0E-9);
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {
        "2 | 300 | 5.0 | 120 | 0 | '' | bolt=9 | [balance] phase 2 of 2, rounds 300 of 600, 5.0 rounds a"
            + " second, 120 entities, 1.0 minutes left, 0 shots outliving their rounds [], most"
            + " common [bolt=9]",
        "1 | 10 | 0.0 | 40 | 2 | bolt at 1, 2, 3 fired by no one left in the world | hunter=4"
            + " bolt=2 | [balance] phase 1 of 2, rounds 10 of 600, 0.0 rounds a second, 40"
            + " entities, unknown left, 2 shots outliving their rounds [bolt at 1, 2, 3 fired by no"
            + " one left in the world], most common [hunter=4, bolt=2]"
      })
  @DisplayName(
      "the progress line names the phase, rounds, rate, entities, time left, stray shots and the"
          + " most common entities")
  void line(
      final int phase,
      final int done,
      final double rate,
      final int entities,
      final int strays,
      final String named,
      final String common,
      final String line) {
    assertEquals(
        line,
        Progress.line(
            new Progress.Position(phase, 2, done, 600),
            rate,
            entities,
            strays,
            named.isEmpty() ? List.of() : List.of(named),
            List.of(common.split(" "))));
  }
}
