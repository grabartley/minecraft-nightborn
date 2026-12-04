package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class KnifeStatsTest {

  @ParameterizedTest(name = "{0} damage: +{1} over a bare hand")
  @CsvSource({"5, 4.0", "1, 0.0", "12, 11.0"})
  @DisplayName("the knife's damage is its total blow, a bare hand of 1 included")
  void damage(final int damage, final double modifier) {
    assertEquals(modifier, KnifeStats.damageModifier(damage), 1.0E-9);
  }

  @ParameterizedTest(name = "one blow every {0} ticks: {1}")
  @CsvSource({"12, -2.3333", "20, -3.0", "5, 0.0", "0, 16.0"})
  @DisplayName("the knife's blow time turns into the hand's attack speed")
  void speed(final int ticks, final double modifier) {
    assertEquals(modifier, KnifeStats.speedModifier(ticks), 1.0E-4);
  }
}
