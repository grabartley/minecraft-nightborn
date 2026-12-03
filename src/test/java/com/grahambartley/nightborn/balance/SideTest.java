package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SideTest {

  @ParameterizedTest(name = "{0} faces {1} and reads {2}")
  @CsvSource({"VAMPIRES, HUNTERS, vampires", "HUNTERS, VAMPIRES, hunters"})
  void other(final Side side, final Side other, final String label) {
    assertEquals(other, side.other());
    assertEquals(label, side.label());
  }
}
