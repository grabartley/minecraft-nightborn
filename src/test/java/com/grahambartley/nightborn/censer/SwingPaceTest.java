package com.grahambartley.nightborn.censer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SwingPaceTest {

  @ParameterizedTest(name = "last {0}, now {1}: counts {2}")
  @CsvSource(
      value = {
        "none, 100, true",
        "100, 110, false",
        "100, 123, false",
        "100, 124, true",
        "100, 50, true"
      },
      nullValues = "none")
  @DisplayName("only one swing in each long-form blow burns incense and lays smoke")
  void counts(final Long last, final long now, final boolean counts) {
    assertEquals(counts, SwingPace.counts(last, now, 24));
  }
}
