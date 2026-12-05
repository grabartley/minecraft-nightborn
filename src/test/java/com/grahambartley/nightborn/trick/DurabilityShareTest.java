package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DurabilityShareTest {

  @ParameterizedTest(name = "{0} of {1} worn, into {2}: {3}")
  @CsvSource({
    "0, 250, 180, 0",
    "125, 250, 180, 90",
    "90, 180, 500, 250",
    "249, 250, 180, 179",
    "300, 250, 180, 179",
    "10, 0, 180, 0"
  })
  @DisplayName("a grade keeps the share of wear, and never makes a broken weapon")
  void carries(final int damage, final int from, final int to, final int carried) {
    assertEquals(carried, DurabilityShare.carry(damage, from, to));
  }
}
