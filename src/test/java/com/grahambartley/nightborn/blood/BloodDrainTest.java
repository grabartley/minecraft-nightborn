package com.grahambartley.nightborn.blood;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BloodDrainTest {

  @ParameterizedTest(name = "{0} exhaustion at {1}%, rate {2}: {3}")
  @CsvSource({
    "0.1, 25, 1.0, 0.025",
    "4.0, 25, 1.0, 1.0",
    "4.0, 25, 0.7, 0.7",
    "4.0, 25, 2.0, 2.0",
    "4.0, 100, 1.0, 4.0",
    "4.0, 0, 1.0, 0.0",
    "4.0, -10, 1.0, 0.0",
    "4.0, 25, 0.0, 0.01",
    "4.0, 25, -1.0, 0.01"
  })
  @DisplayName("a vampire's actions cost a share of a human's hunger, slowed by age and Thrift")
  void actionCost(
      final float exhaustion, final int percent, final double rate, final float expected) {
    assertEquals(expected, BloodDrain.actionCost(exhaustion, percent, rate), 1.0E-6F);
  }
}
