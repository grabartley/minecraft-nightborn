package com.grahambartley.nightborn.fight;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.OptionalDouble;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FixedBodiesTest {

  @ParameterizedTest(name = "fixed {0} over base {1}, multiplied {2}, plus {3}: {4}")
  @CsvSource({
    "50, 30, 0, 0, 20",
    "10, 30, 0, 0, -20",
    "195, 20, 1, 0, 77.5",
    "14, 1, 0, 2, 11",
    "20, 20, 0, 0, 0",
    "100, 10, -1, 0, 90"
  })
  @DisplayName(
      "a fixed body lands on the setting once the vampire's doubled health and bare hands are"
          + " added on top")
  void landsOnTheSetting(
      final double fixed,
      final double base,
      final double multiplier,
      final double added,
      final double modifier) {
    assertEquals(
        OptionalDouble.of(modifier),
        FixedBodies.modifier(OptionalDouble.of(fixed), base, multiplier, added));
  }

  @ParameterizedTest(name = "base {0}")
  @CsvSource({"0", "20", "60"})
  @DisplayName("a body with nothing fixed is left alone")
  void leavesAnUnfixedBodyAlone(final double base) {
    assertEquals(
        OptionalDouble.empty(), FixedBodies.modifier(OptionalDouble.empty(), base, 1.0, 2.0));
  }
}
