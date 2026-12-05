package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ReloadTimingTest {

  @ParameterizedTest(name = "foe at {0}, held {1}: reloads {2}")
  @CsvSource({
    "2, false, false",
    "5, false, false",
    "5.1, false, true",
    "12, false, true",
    "2, true, true"
  })
  @DisplayName("a hunter reloads only with its foe beyond five blocks or held")
  void allowed(final double distance, final boolean held, final boolean allowed) {
    assertEquals(allowed, ReloadTiming.allowed(distance, held, 5.0F));
  }
}
