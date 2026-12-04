package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WindowBlowsTest {

  @ParameterizedTest(name = "vampire {0}, melee {1}, held {2}: window {3}")
  @CsvSource({
    "true, true, true, true",
    "true, true, false, false",
    "true, false, true, false",
    "false, true, true, false"
  })
  @DisplayName("a window blow is a direct melee blow on a held vampire")
  void opensOnlyOnAHeldVampire(
      final boolean vampire, final boolean melee, final boolean held, final boolean window) {
    assertEquals(window, WindowBlows.window(vampire, melee, held));
  }
}
