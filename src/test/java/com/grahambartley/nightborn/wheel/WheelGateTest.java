package com.grahambartley.nightborn.wheel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WheelGateTest {

  @ParameterizedTest(name = "main hand {0}, own use {1}, spectator {2} -> {3}")
  @CsvSource({
    "true, false, false, true",
    "false, false, false, false",
    "true, true, false, false",
    "true, false, true, false",
    "false, true, true, false"
  })
  @DisplayName("the wheel opens from the main hand unless the held item has a use of its own")
  void opens(
      final boolean mainHand,
      final boolean keepsOwnUse,
      final boolean spectator,
      final boolean opens) {
    assertEquals(opens, WheelGate.opens(mainHand, keepsOwnUse, spectator));
  }

  @ParameterizedTest(name = "main hand {0}, empty {1}, sneaking {2}, spectator {3} -> {4}")
  @CsvSource({
    "true, true, false, false, true",
    "false, true, false, false, false",
    "true, false, false, false, false",
    "true, true, true, false, false",
    "true, true, false, true, false",
    "false, false, true, true, false"
  })
  @DisplayName("a bare main hand opens the wheel unless sneaking to bite or spectating")
  void opensBareHanded(
      final boolean mainHand,
      final boolean emptyHand,
      final boolean sneaking,
      final boolean spectator,
      final boolean opens) {
    assertEquals(opens, WheelGate.opensBareHanded(mainHand, emptyHand, sneaking, spectator));
  }
}
