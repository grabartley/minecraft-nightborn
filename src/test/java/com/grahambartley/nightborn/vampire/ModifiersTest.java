package com.grahambartley.nightborn.vampire;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ModifiersTest {

  @ParameterizedTest(name = "{0} of {1}: {2}")
  @CsvSource({
    "24, 24, 1.0",
    "12, 24, 0.5",
    "0, 24, 0.0",
    "30, 24, 1.0",
    "-4, 24, 0.0",
    "5, 0, 1.0"
  })
  @DisplayName("a body keeps the share of its health it had, between none and all of it")
  void healthShare(final float health, final float maxHealth, final float share) {
    assertEquals(share, Modifiers.healthShare(health, maxHealth), 0.0001F);
  }
}
