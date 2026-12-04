package com.grahambartley.nightborn.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CommandWheelScreenTest {

  @ParameterizedTest(name = "chosen {0}, connected {1} -> {2}")
  @CsvSource({
    "false, true, true",
    "true, true, false",
    "false, false, false",
    "true, false, false"
  })
  @DisplayName("a wheel closed without a choice tells the server, so the person stops waiting")
  void sendsClose(final boolean chosen, final boolean connected, final boolean expected) {
    assertEquals(expected, CommandWheelScreen.sendsClose(chosen, connected));
  }
}
