package com.grahambartley.nightborn.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HealthBarLayoutTest {

  @ParameterizedTest(name = "vampire {0}, max {1} -> {2}")
  @CsvSource({"true, 41, true", "true, 78, true", "true, 40, false", "false, 80, false"})
  @DisplayName("only a vampire with more than two rows of hearts sees the bar")
  void shows(final boolean vampire, final float max, final boolean shows) {
    assertEquals(shows, HealthBarLayout.shows(vampire, max));
  }

  @ParameterizedTest(name = "{0} (was {1}) of {2} + {3} -> {4}, {5}, {6}")
  @CsvSource({
    "52, 52, 78, 0, 49, 0, 0",
    "78, 78, 78, 0, 73, 0, 0",
    "30, 40, 78, 0, 28, 9, 0",
    "78, 78, 78, 8, 66, 0, 7",
    "0, 0, 78, 0, 0, 0, 0",
    "50, 30, 78, 0, 47, 0, 0",
    "60, 60, 50, 0, 73, 0, 0"
  })
  @DisplayName("the bar fills for health, shows the blow just taken and adds absorption after")
  void layout(
      final float health,
      final float shown,
      final float max,
      final float absorption,
      final int fill,
      final int wound,
      final int extra) {
    assertEquals(
        new HealthBarLayout(fill, wound, extra),
        HealthBarLayout.of(health, shown, max, absorption));
  }

  @ParameterizedTest(name = "{0} -> {1}")
  @CsvSource({"51.2, 52", "78, 78", "0, 0", "-3, 0", "0.1, 1"})
  @DisplayName("the number on the bar is whole health, rounded up as the hearts are")
  void label(final float health, final String label) {
    assertEquals(label, HealthBarLayout.label(health));
  }
}
