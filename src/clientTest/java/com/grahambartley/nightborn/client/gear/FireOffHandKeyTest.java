package com.grahambartley.nightborn.client.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FireOffHandKeyTest {

  @ParameterizedTest(name = "held {0}, using {1}, off hand {2}: keeps use {3}")
  @CsvSource({
    "true, true, true, true",
    "true, true, false, false",
    "true, false, true, false",
    "false, true, true, false"
  })
  @DisplayName("holding the key keeps only an off-hand use going")
  void keepsUse(
      final boolean held, final boolean using, final boolean offHand, final boolean keeps) {
    assertEquals(keeps, FireOffHandKey.keepsUse(held, using, offHand));
  }
}
