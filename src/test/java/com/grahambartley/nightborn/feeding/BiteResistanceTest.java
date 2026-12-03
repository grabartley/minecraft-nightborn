package com.grahambartley.nightborn.feeding;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BiteResistanceTest {

  @ParameterizedTest(name = "{0}s with {1} resistance: {2}s")
  @CsvSource({
    "30, 0.0, 30",
    "30, 0.5, 15",
    "30, 0.35, 20",
    "30, 1.0, 0",
    "30, 2.0, 0",
    "0, 0.5, 0"
  })
  @DisplayName("bite resistance shortens the Weakness after a bite")
  void weaknessSeconds(final int seconds, final double resistance, final int left) {
    assertEquals(left, BiteResistance.weaknessSeconds(seconds, resistance));
  }
}
