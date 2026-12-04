package com.grahambartley.nightborn.fight;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StrikeHealingTest {

  @ParameterizedTest(name = "vampire {0}, direct {1}, empty {2}, bite {3}, blood {4} -> {5}")
  @CsvSource({
    "true, true, true, false, true, true",
    "false, true, true, false, true, false",
    "true, false, true, false, true, false",
    "true, true, false, false, true, false",
    "true, true, true, true, true, false",
    "true, true, true, false, false, false"
  })
  @DisplayName(
      "only a vampire's direct empty-hand blow on a creature with drinkable blood heals, and"
          + " never a bite")
  void heals(
      final boolean vampire,
      final boolean direct,
      final boolean empty,
      final boolean bite,
      final boolean drinkable,
      final boolean heals) {
    assertEquals(heals, StrikeHealing.heals(vampire, direct, empty, bite, drinkable));
  }

  @ParameterizedTest(name = "{0} dealt at {1}% -> {2}")
  @CsvSource({"4, 30, 1.2", "10, 30, 3", "4, 0, 0", "4, 100, 4", "-2, 30, 0", "4, -10, 0"})
  @DisplayName("a strike heals that share of the damage it dealt")
  void healed(final float dealt, final int percent, final float healed) {
    assertEquals(healed, StrikeHealing.healed(dealt, percent), 0.0001F);
  }

  @ParameterizedTest(name = "{0} -> {1} dealt {2}")
  @CsvSource({"20, 16, 4", "20, 20, 0", "3, -5, 3", "5, 0, 5", "10, 12, 0"})
  @DisplayName("damage dealt is the health and absorption the blow took, never more than there was")
  void dealt(final float before, final float after, final float dealt) {
    assertEquals(dealt, StrikeHealing.dealt(before, after), 0.0001F);
  }
}
