package com.grahambartley.nightborn.fight;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GrowthTest {

  @ParameterizedTest(name = "{0} grown {1}% over {2} steps -> {3}")
  @CsvSource({
    "40, 25, 0, 40.0",
    "40, 25, 1, 50.0",
    "40, 25, 3, 78.125",
    "4, 26, 3, 8.001504",
    "22, 15, 2, 29.095",
    "10, 0, 5, 10.0",
    "10, -5, 2, 10.0",
    "10, 50, -1, 10.0"
  })
  @DisplayName("each step grows the value by the same share of itself")
  void compounds(final double base, final int percent, final int steps, final double grown) {
    assertEquals(grown, Growth.compound(base, percent, steps), 0.0001);
  }

  @ParameterizedTest(name = "{0} grown {1}% over {2} steps rounds to {3}")
  @CsvSource({"40, 25, 2, 62", "40, 25, 3, 78", "22, 15, 1, 25", "22, 15, 3, 33", "20, 25, 1, 25"})
  @DisplayName("a rounded curve lands on whole health, halves going to the even side")
  void rounds(final double base, final int percent, final int steps, final double rounded) {
    assertEquals(rounded, Growth.rounded(base, percent, steps));
  }
}
