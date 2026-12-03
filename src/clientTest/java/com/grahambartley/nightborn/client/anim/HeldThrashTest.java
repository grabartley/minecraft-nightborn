package com.grahambartley.nightborn.client.anim;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HeldThrashTest {

  @ParameterizedTest(name = "struggles {0} at {1}: kicks at {2}")
  @CsvSource({
    "true, 0.0, 0.35",
    "true, 0.5, 0.675",
    "true, 1.0, 1.0",
    "true, 2.0, 1.0",
    "false, 1.0, 0.12",
    "false, 0.0, 0.12"
  })
  @DisplayName(
      "a struggling victim kicks harder as its bar fills, and one that cannot just twitches")
  void speed(final boolean struggles, final float struggle, final float speed) {
    assertEquals(speed, HeldThrash.speed(struggles, struggle), 1.0E-5F);
  }
}
