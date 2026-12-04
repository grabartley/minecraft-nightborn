package com.grahambartley.nightborn.vampire;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HealthShareTest {

  @ParameterizedTest(name = "{0} of {1}, now {2} -> {3}")
  @CsvSource({
    "26, 53, 40, 19.622641",
    "53, 53, 40, 40",
    "20, 40, 50, 25",
    "40, 40, 40, 40",
    "10, 0, 40, 10",
    "30, 40, 0, 0",
    "0, 40, 50, 0"
  })
  @DisplayName("a body that changes keeps the share of health it had")
  void keepsTheShare(final float health, final float oldMax, final float newMax, final float kept) {
    assertEquals(kept, HealthShare.kept(health, oldMax, newMax), 0.0001F);
  }
}
