package com.grahambartley.nightborn.house;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GuestAskingTest {

  @ParameterizedTest(name = "bare hand {0}, vampire {1}, fighting {2}, unable {3} -> {4}")
  @CsvSource({
    "true, true, false, false, true",
    "false, true, false, false, false",
    "true, false, false, false, false",
    "true, true, true, false, false",
    "true, true, false, true, false"
  })
  @DisplayName("a vampire answers a bare-handed vampire who is not fighting it")
  void asks(
      final boolean bareHand,
      final boolean vampire,
      final boolean fighting,
      final boolean unable,
      final boolean answers) {
    assertEquals(answers, GuestAsking.asks(bareHand, vampire, fighting, unable));
  }
}
