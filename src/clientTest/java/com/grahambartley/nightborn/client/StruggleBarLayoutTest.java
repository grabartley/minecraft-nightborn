package com.grahambartley.nightborn.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StruggleBarLayoutTest {

  @ParameterizedTest(name = "{0}x{1} at {2}: bar at {3},{4} filled {5}, text at {6}")
  @CsvSource({
    "427, 240, 0.0, 122, 168, 0, 158",
    "427, 240, 0.5, 122, 168, 91, 158",
    "427, 240, 1.0, 122, 168, 182, 158",
    "640, 360, 1.5, 229, 288, 182, 278",
    "640, 360, -0.5, 229, 288, 0, 278"
  })
  @DisplayName("the struggle bar sits centred above the hotbar and fills with the struggle")
  void lays(
      final int width,
      final int height,
      final float share,
      final int x,
      final int y,
      final int fill,
      final int textY) {
    assertEquals(
        new StruggleBarLayout(x, y, fill, textY), StruggleBarLayout.of(width, height, share));
  }
}
