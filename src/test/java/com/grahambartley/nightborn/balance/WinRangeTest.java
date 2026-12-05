package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.balance.Band.Unit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WinRangeTest {

  @ParameterizedTest(name = "{0} over {1} rounds: {2} to {3}")
  @CsvSource({
    "0.5, 100, 0.4038, 0.5962",
    "0.0, 20, 0.0, 0.1611",
    "1.0, 20, 0.8389, 1.0",
    "0.1, 10, 0.0179, 0.4042",
    "0.5, 0, 0.0, 1.0"
  })
  @DisplayName("the range is the 95% Wilson score interval of the share")
  void wilson(final double share, final int rounds, final double low, final double high) {
    final WinRange range = WinRange.of(share, rounds);
    assertEquals(low, range.low(), 1e-4);
    assertEquals(high, range.high(), 1e-4);
  }

  @ParameterizedTest(name = "{0} to {1} against 55% to 65%: {2}")
  @CsvSource({
    "0.57, 0.63, true",
    "0.10, 0.20, true",
    "0.70, 0.90, true",
    "0.50, 0.60, false",
    "0.60, 0.70, false",
    "0.40, 0.80, false"
  })
  @DisplayName("a verdict is settled only when the whole range falls on one side of it")
  void settles(final double low, final double high, final boolean settled) {
    assertEquals(settled, new WinRange(low, high).settles(Band.between(0.55, 0.65, Unit.SHARE)));
  }

  @ParameterizedTest(name = "{0} to {1} against 95% or more: {2}")
  @CsvSource({"0.96, 1.0, true", "0.80, 0.94, true", "0.90, 0.99, false"})
  void settlesOpenBand(final double low, final double high, final boolean settled) {
    assertEquals(settled, new WinRange(low, high).settles(Band.atLeast(0.95, Unit.SHARE)));
  }
}
