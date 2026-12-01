package com.grahambartley.nightborn.client.wound;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PieceLifeTest {

  @ParameterizedTest(name = "age {0}, vampire {1}: alpha {2}, scale {3}, crumbling {4}, over {5}")
  @CsvSource({
    "0, false, 1.0, 1.0, false, false",
    "1159, false, 1.0, 1.0, false, false",
    "1180, false, 0.5, 1.0, false, false",
    "1200, false, 0.0, 1.0, false, true",
    "0, true, 1.0, 1.0, false, false",
    "59, true, 1.0, 1.0, false, false",
    "60, true, 1.0, 1.0, true, false",
    "70, true, 1.0, 0.5, true, false",
    "80, true, 0.0, 0.0, false, true"
  })
  @DisplayName("a human's piece lies a minute and fades, a vampire's crumbles after three seconds")
  void life(
      final int age,
      final boolean vampire,
      final float alpha,
      final float scale,
      final boolean crumbling,
      final boolean over) {
    assertEquals(new PieceLife(alpha, scale, crumbling, over), PieceLife.at(age, vampire));
  }
}
