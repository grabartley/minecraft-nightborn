package com.grahambartley.nightborn.fight;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WindUpTest {

  @ParameterizedTest(
      name = "tell {0}, swing {1} at {2}, foe in reach {3}, charging {4}, airborne {5}: {6}")
  @CsvSource({
    "true, false, 0.0, false, false, false, true",
    "false, true, 0.0, true, false, false, true",
    "false, true, 0.49, true, false, false, true",
    "false, true, 0.5, true, false, false, false",
    "false, true, 0.2, false, false, false, false",
    "false, false, 0.2, true, false, false, false",
    "false, false, 0.0, false, true, true, true",
    "false, false, 0.0, false, true, false, false",
    "false, false, 0.0, false, false, true, false",
    "false, false, 0.0, false, false, false, false"
  })
  @DisplayName("a tell, the first half of a swing at a foe in reach, or a charge in the air")
  void windingUp(
      final boolean telling,
      final boolean swinging,
      final float progress,
      final boolean inReach,
      final boolean charging,
      final boolean airborne,
      final boolean windingUp) {
    assertEquals(
        windingUp, WindUp.windingUp(telling, swinging, progress, inReach, charging, airborne));
  }
}
