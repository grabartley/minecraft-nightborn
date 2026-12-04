package com.grahambartley.nightborn.wheel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WheelHoldTest {

  @ParameterizedTest(name = "alive {0}, fighting {1}, in reach {2}, open {3} -> {4}")
  @CsvSource({
    "true, false, true, 0, true",
    "true, false, true, 200, true",
    "false, false, true, 20, false",
    "true, true, true, 20, false",
    "true, false, false, 20, false"
  })
  @DisplayName(
      "a mob waits for a player with its wheel open, until a fight, distance or a long wait ends it")
  void keeps(
      final boolean alive,
      final boolean fighting,
      final boolean inReach,
      final long openTicks,
      final boolean expected) {
    assertEquals(expected, WheelHold.keeps(alive, fighting, inReach, openTicks));
  }

  @ParameterizedTest(name = "{0} ticks past the limit -> {1}")
  @CsvSource({"-1, true", "0, false", "1, false"})
  @DisplayName("a wheel left open lets the mob go once the limit is reached")
  void limit(final long past, final boolean expected) {
    assertEquals(expected, WheelHold.keeps(true, false, true, WheelHold.MOST_TICKS + past));
  }
}
