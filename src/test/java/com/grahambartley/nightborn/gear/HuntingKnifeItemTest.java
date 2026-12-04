package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HuntingKnifeItemTest {

  @ParameterizedTest(name = "hand {0}: {1} damage")
  @CsvSource({"1.0, 5.0"})
  @DisplayName("the knife hits for 5 in a bare hand of 1")
  void hitsForFive(final float hand, final float damage) {
    assertEquals(damage, hand + HuntingKnifeItem.BLADE_DAMAGE);
  }

  @ParameterizedTest(name = "base speed {0}: one blow every {1} ticks")
  @CsvSource({"4.0, 12.0"})
  @DisplayName("the knife strikes once every 12 ticks")
  void strikesEveryTwelveTicks(final float base, final float ticks) {
    assertEquals(ticks, 20.0F / (base + HuntingKnifeItem.attackSpeedModifier()), 1.0E-3F);
  }
}
