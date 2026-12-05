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

  @ParameterizedTest(name = "ranged {0}, busy {1}, breaking {2}, spectating {3}: fires {4}")
  @CsvSource({
    "true, false, false, false, true",
    "true, true, false, false, false",
    "true, false, true, false, false",
    "true, false, false, true, false",
    "false, false, false, false, false"
  })
  @DisplayName("the key only works a ranged weapon in the off hand of a free player")
  void fires(
      final boolean ranged,
      final boolean busy,
      final boolean breaking,
      final boolean spectating,
      final boolean fires) {
    assertEquals(fires, FireOffHandKey.fires(ranged, busy, breaking, spectating));
  }
}
