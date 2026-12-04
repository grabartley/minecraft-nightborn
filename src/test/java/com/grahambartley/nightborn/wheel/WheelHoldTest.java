package com.grahambartley.nightborn.wheel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WheelHoldTest {

  @ParameterizedTest(name = "holder {0}, alive {1}, fighting {2}, in reach {3}, open {4} -> {5}")
  @CsvSource({
    "true, true, false, true, 0, true",
    "true, true, false, true, 200, true",
    "true, true, false, true, 1199, true",
    "true, true, false, true, 1200, false",
    "true, true, false, true, -1, false",
    "false, true, false, true, 20, false",
    "true, false, false, true, 20, false",
    "true, true, true, true, 20, false",
    "true, true, false, false, 20, false"
  })
  @DisplayName(
      "a mob waits for a player with its wheel open, until a fight, distance or a long wait ends it")
  void keeps(
      final boolean holder,
      final boolean alive,
      final boolean fighting,
      final boolean inReach,
      final long openTicks,
      final boolean expected) {
    assertEquals(expected, WheelHold.keeps(holder, alive, fighting, inReach, openTicks));
  }
}
