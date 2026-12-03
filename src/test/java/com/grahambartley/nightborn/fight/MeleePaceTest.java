package com.grahambartley.nightborn.fight;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MeleePaceTest {

  @ParameterizedTest(name = "vampire {0}, guild {1}, speed {2}, strike {3}, base {4} -> {5}")
  @CsvSource({
    "true, false, 4.0, 16, 20, 16",
    "true, true, 1.6, 16, 20, 16",
    "false, true, 1.6, 16, 20, 13",
    "false, true, 2.0, 16, 20, 10",
    "false, true, 4.0, 16, 20, 5",
    "false, false, 1.6, 16, 20, 20",
    "false, false, 1.6, 16, 7, 7"
  })
  @DisplayName(
      "a vampire strikes at its own pace, a guild fighter at its weapon's, and any other mob as"
          + " before")
  void cooldown(
      final boolean vampire,
      final boolean guild,
      final double speed,
      final int strikeTicks,
      final int base,
      final int ticks) {
    assertEquals(ticks, MeleePace.cooldown(vampire, guild, speed, strikeTicks, base));
  }

  @ParameterizedTest(name = "{0} a second -> every {1} ticks")
  @CsvSource({"1.25, 16", "1.6, 13", "4.0, 5", "0.0, 20", "-1.0, 20", "100.0, 1"})
  @DisplayName("strikes a second turn into ticks between strikes, never fewer than one")
  void ticks(final double perSecond, final int ticks) {
    assertEquals(ticks, MeleePace.ticks(perSecond));
  }

  @ParameterizedTest(name = "fist {0} with {1} -> {2}")
  @CsvSource({"4.0, -2.4, 1.6", "4.0, -2.0, 2.0", "4.0, 0.0, 4.0"})
  @DisplayName("a weapon's speed is the fist's pace plus its own modifier, as for a player")
  void speed(final double fist, final double modifier, final double speed) {
    assertEquals(speed, MeleePace.speed(fist, modifier), 0.0001);
  }
}
