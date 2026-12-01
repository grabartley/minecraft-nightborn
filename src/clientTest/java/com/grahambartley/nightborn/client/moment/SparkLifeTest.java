package com.grahambartley.nightborn.client.moment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SparkLifeTest {

  @ParameterizedTest(name = "age {0} of {1} -> alpha {2}, scale {3}")
  @CsvSource({
    "0, 100, 0, 1",
    "6, 100, 0.5, 0.973",
    "12, 100, 1, 0.946",
    "50, 100, 1, 0.775",
    "82.5, 100, 0.5, 0.629",
    "100, 100, 0, 0.55",
    "140, 100, 0, 0.55",
    "5, 0, 0, 0.55"
  })
  @DisplayName("a spark eases in, holds steady, shrinks a little and eases out")
  void life(final float age, final int maxAge, final float alpha, final float scale) {
    assertEquals(alpha, SparkLife.alpha(age, maxAge), 1.0E-3F);
    assertEquals(scale, SparkLife.scale(age, maxAge), 1.0E-3F);
  }

  @ParameterizedTest(name = "life of {0} ticks")
  @CsvSource({"50", "65", "80"})
  @DisplayName("a spark never flashes: its light changes by a small step each tick")
  void neverFlashes(final int maxAge) {
    for (int age = 0; age < maxAge; age++) {
      final float step = Math.abs(SparkLife.alpha(age + 1, maxAge) - SparkLife.alpha(age, maxAge));
      assertTrue(step <= 0.2F, "alpha jumps " + step + " at " + age);
    }
  }
}
