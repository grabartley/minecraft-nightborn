package com.grahambartley.nightborn.fight;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AttackChargeTest {

  @ParameterizedTest(name = "charge {0}: strong {1}")
  @CsvSource({"1.0, true", "0.91, true", "0.9, false", "0.5, false", "0.0, false"})
  @DisplayName("a blow is strong only when the swing was charged past nine tenths, as vanilla's")
  void strong(final float charge, final boolean strong) {
    assertEquals(strong, AttackCharge.strong(charge));
  }
}
