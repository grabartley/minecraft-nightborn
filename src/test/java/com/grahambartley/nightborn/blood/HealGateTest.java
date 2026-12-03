package com.grahambartley.nightborn.blood;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HealGateTest {

  @ParameterizedTest(
      name = "regen {0}, downed {1}, bleeding {2}, burning {3}, held {4}, hurt {5}: {6}")
  @CsvSource({
    "true, false, false, false, false, false, true",
    "false, false, false, false, false, false, false",
    "true, true, false, false, false, false, false",
    "true, false, true, false, false, false, false",
    "true, false, false, true, false, false, false",
    "true, false, false, false, true, false, false",
    "true, false, false, false, false, true, false",
    "false, true, true, true, true, true, false"
  })
  @DisplayName(
      "a vampire may heal only with natural regeneration on, not downed, bleeding, burning in"
          + " the sun, held in a bite or just hurt")
  void open(
      final boolean regeneration,
      final boolean downed,
      final boolean bleeding,
      final boolean burning,
      final boolean held,
      final boolean hurt,
      final boolean open) {
    assertEquals(
        open, new HealGate.Signs(regeneration, downed, bleeding, burning, held, hurt).open());
  }

  @ParameterizedTest(name = "{0} ticks since hurt, pause {1} s: paused {2}")
  @CsvSource({"0, 3, true", "59, 3, true", "60, 3, false", "400, 3, false", "0, 0, false"})
  @DisplayName("damage pauses healing for the set number of seconds")
  void paused(final int ticks, final int seconds, final boolean paused) {
    assertEquals(paused, HealGate.paused(ticks, seconds));
  }
}
