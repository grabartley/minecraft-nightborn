package com.grahambartley.nightborn.fight;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MeleePaceTest {

  @ParameterizedTest(
      name = "vampire {0}, empty hand {1}, guild {2}, speed {3}, strike {4}, base {5} -> {6}")
  @CsvSource({
    "true, true, false, 4.0, 16, 20, 16",
    "true, true, true, 1.6, 16, 20, 16",
    "true, false, false, 1.6, 16, 20, 13",
    "false, true, true, 4.0, 16, 20, 5",
    "false, false, true, 1.6, 16, 20, 13",
    "false, false, true, 2.0, 16, 20, 10",
    "false, false, false, 1.6, 16, 20, 20",
    "false, true, false, 1.6, 16, 7, 7"
  })
  @DisplayName(
      "a vampire's empty hand strikes at its own pace, a held weapon at the weapon's pace, and any"
          + " other mob as before")
  void cooldown(
      final boolean vampire,
      final boolean emptyHand,
      final boolean guild,
      final double speed,
      final int strikeTicks,
      final int base,
      final int ticks) {
    assertEquals(ticks, MeleePace.cooldown(vampire, emptyHand, guild, speed, strikeTicks, base));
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

  @ParameterizedTest(name = "pace {0}, age {1}, last blow at {2}: waits {3}")
  @CsvSource({
    "13, 100, 100, 13",
    "13, 105, 100, 8",
    "13, 113, 100, 0",
    "13, 500, 100, 0",
    "20, 10, 0, 10",
    "13, 90, 100, 13"
  })
  @DisplayName("a mob that takes up its swing again waits out what is left of its weapon's pace")
  void remaining(final int pace, final int age, final int lastAttack, final int waits) {
    assertEquals(waits, MeleePace.remaining(pace, age, lastAttack));
  }
}
