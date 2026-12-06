package com.grahambartley.nightborn.mob.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SweepBlowsTest {

  @ParameterizedTest(
      name = "sweeps {0}, landed {1}, struck at {2}, alive {3}, in reach {4}: hit too {5}")
  @CsvSource({
    "true, true, false, true, true, true",
    "false, true, false, true, true, false",
    "true, false, false, true, true, false",
    "true, true, true, true, true, false",
    "true, true, false, false, true, false",
    "true, true, false, true, false, false"
  })
  @DisplayName("a sweeping blow that lands also hits every other living foe in reach, once")
  void reaches(
      final boolean sweeps,
      final boolean landed,
      final boolean struckAt,
      final boolean alive,
      final boolean inReach,
      final boolean hit) {
    assertEquals(hit, SweepBlows.reaches(sweeps, landed, struckAt, alive, inReach));
  }
}
