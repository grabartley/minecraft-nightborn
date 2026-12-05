package com.grahambartley.nightborn.raid;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HouseNoiseTest {

  @ParameterizedTest(name = "spectator {0}, creative {1}, alive {2}, vampire {3}: {4}")
  @CsvSource({
    "false, false, true, false, true",
    "true, false, true, false, false",
    "false, true, true, false, false",
    "false, false, false, false, false",
    "false, false, true, true, false"
  })
  @DisplayName(
      "a sleeping house hears only a living intruder in survival who is not one of its kind")
  void heard(
      final boolean spectator,
      final boolean creative,
      final boolean alive,
      final boolean vampire,
      final boolean heard) {
    assertEquals(heard, HouseNoise.heard(spectator, creative, alive, vampire));
  }
}
