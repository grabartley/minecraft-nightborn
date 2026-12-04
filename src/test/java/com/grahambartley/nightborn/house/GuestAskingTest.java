package com.grahambartley.nightborn.house;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GuestAskingTest {

  @ParameterizedTest(
      name =
          "main {0}, empty {1}, sneak {2}, spectator {3}, vampire {4}, fight {5}, unable {6} -> {7}")
  @CsvSource({
    "true, true, false, false, true, false, false, true",
    "false, true, false, false, true, false, false, false",
    "true, false, false, false, true, false, false, false",
    "true, true, true, false, true, false, false, false",
    "true, true, false, true, true, false, false, false",
    "true, true, false, false, false, false, false, false",
    "true, true, false, false, true, true, false, false",
    "true, true, false, false, true, false, true, false"
  })
  @DisplayName("a vampire answers a bare-handed vampire who is not fighting it")
  void asks(
      final boolean mainHand,
      final boolean emptyHand,
      final boolean sneaking,
      final boolean spectator,
      final boolean vampire,
      final boolean fighting,
      final boolean unable,
      final boolean answers) {
    assertEquals(
        answers,
        GuestAsking.asks(mainHand, emptyHand, sneaking, spectator, vampire, fighting, unable));
  }
}
