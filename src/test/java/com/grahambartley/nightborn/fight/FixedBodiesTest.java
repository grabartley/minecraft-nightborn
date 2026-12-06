package com.grahambartley.nightborn.fight;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.OptionalDouble;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FixedBodiesTest {

  @ParameterizedTest(name = "fixed {0} over a base of {1}: {2}")
  @CsvSource({"195, 20, 175", "50, 30, 20", "14, 2, 12", "10, 30, -20", "20, 20, 0"})
  @DisplayName("a fixed body tops its base up, or down, to exactly the setting")
  void topsTheBaseUpToTheSetting(final double fixed, final double base, final double modifier) {
    assertEquals(OptionalDouble.of(modifier), FixedBodies.modifier(OptionalDouble.of(fixed), base));
  }

  @ParameterizedTest(name = "base {0}")
  @CsvSource({"0", "20", "60"})
  @DisplayName("a body with nothing fixed is left alone")
  void leavesAnUnfixedBodyAlone(final double base) {
    assertEquals(OptionalDouble.empty(), FixedBodies.modifier(OptionalDouble.empty(), base));
  }
}
