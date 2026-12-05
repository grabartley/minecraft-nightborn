package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OffHandAimTest {

  @ParameterizedTest(
      name = "loaded {0}, winding up {1}, sight {2}, range {3}, bolts {4}, in reach {5}: {6}")
  @CsvSource({
    "true, true, true, true, true, false, FIRE",
    "true, false, true, true, true, false, WAIT",
    "true, true, false, true, true, false, WAIT",
    "true, true, true, false, true, false, WAIT",
    "false, true, true, true, true, false, RELOAD",
    "false, true, true, true, true, true, WAIT",
    "false, false, false, false, false, false, WAIT"
  })
  @DisplayName("the player-like hunter fires into a wind-up and reloads out of reach")
  void decides(
      final boolean loaded,
      final boolean windingUp,
      final boolean inSight,
      final boolean inRange,
      final boolean boltsLeft,
      final boolean inReach,
      final OffHandAim.Act act) {
    assertEquals(act, OffHandAim.decide(loaded, windingUp, inSight, inRange, boltsLeft, inReach));
  }
}
