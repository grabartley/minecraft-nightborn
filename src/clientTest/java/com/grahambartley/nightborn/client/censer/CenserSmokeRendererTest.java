package com.grahambartley.nightborn.client.censer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CenserSmokeRendererTest {

  @ParameterizedTest(name = "radius {0}: x{1}")
  @CsvSource({"1.25, 1.0", "2.5, 2.0", "0.625, 0.5"})
  @DisplayName("the drawn cloud is as wide as the smoke that weakens")
  void scale(final float radius, final float scale) {
    assertEquals(scale, CenserSmokeRenderer.scale(radius), 1.0E-4F);
  }

  @ParameterizedTest(name = "age {0}: {1}")
  @CsvSource({"3, 0.0", "6, 0.0425", "40, 0.85", "86, 0.0"})
  @DisplayName("the cloud is unseen until the swing ends, then thin and pale")
  void alpha(final int age, final float alpha) {
    assertEquals(alpha, CenserSmokeRenderer.alpha(age, 6, 80), 1.0E-4F);
  }
}
