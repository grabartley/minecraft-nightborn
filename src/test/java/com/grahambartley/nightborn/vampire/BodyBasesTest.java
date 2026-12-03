package com.grahambartley.nightborn.vampire;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BodyBasesTest {

  @ParameterizedTest(name = "saved {0}, now {1} -> stale {2}")
  @CsvSource({"30, 20, true", "24, 20, true", "4, 1, true", "20, 20, false", "1, 1, false"})
  @DisplayName("a base saved under the old numbers is stale and the new one replaces it")
  void staleWhenTheNumbersMoved(final double saved, final double current, final boolean stale) {
    assertEquals(stale, BodyBases.stale(saved, current));
  }
}
