package com.grahambartley.nightborn.client.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ChangeFormKeyTest {

  @ParameterizedTest(name = "screen {0}, spectating {1}: {2}")
  @CsvSource({
    "false, false, true",
    "true, false, false",
    "false, true, false",
    "true, true, false"
  })
  @DisplayName(
      "the key reaches the server whenever no screen is open, so a refused press always clicks")
  void sends(final boolean screen, final boolean spectating, final boolean sends) {
    assertEquals(sends, ChangeFormKey.sends(screen, spectating));
  }
}
