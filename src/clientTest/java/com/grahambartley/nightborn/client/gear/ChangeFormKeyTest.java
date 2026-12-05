package com.grahambartley.nightborn.client.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ChangeFormKeyTest {

  @ParameterizedTest(name = "trick {0}, screen {1}, spectating {2}: {3}")
  @CsvSource({
    "true, false, false, true",
    "false, false, false, false",
    "true, true, false, false",
    "true, false, true, false"
  })
  @DisplayName("the key asks the server only with a trick weapon in hand and no screen open")
  void sends(
      final boolean trick, final boolean screen, final boolean spectating, final boolean sends) {
    assertEquals(sends, ChangeFormKey.sends(trick, screen, spectating));
  }
}
