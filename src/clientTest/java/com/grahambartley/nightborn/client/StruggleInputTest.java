package com.grahambartley.nightborn.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StruggleInputTest {

  @ParameterizedTest(name = "down before {0}, down now {1}: a press {2}")
  @CsvSource({
    "false, true, true",
    "true, true, false",
    "true, false, false",
    "false, false, false"
  })
  @DisplayName("holding Jump down counts once, so struggling means pressing again and again")
  void pressed(final boolean before, final boolean now, final boolean pressed) {
    assertEquals(pressed, StruggleInput.pressed(before, now));
  }
}
