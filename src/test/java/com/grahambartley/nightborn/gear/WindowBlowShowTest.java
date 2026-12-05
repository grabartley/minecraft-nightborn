package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WindowBlowShowTest {

  @ParameterizedTest(name = "blocked {0}, taken {1}, window {2}: shows {3}")
  @CsvSource({
    "false, 7.0, true, true",
    "true, 7.0, true, false",
    "false, 0.0, true, false",
    "false, 7.0, false, false"
  })
  @DisplayName("the sound and blood show only on a window blow that lands")
  void showsOnlyALandedWindowBlow(
      final boolean blocked, final float taken, final boolean window, final boolean shows) {
    assertEquals(shows, WindowBlowShow.shows(blocked, taken, window));
  }
}
