package com.grahambartley.nightborn.mob.court;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DeferenceTest {

  @ParameterizedTest(name = "{0} blocks within {1}, occupied {2}, head busy {3}: {4}")
  @CsvSource({
    "2.0, 3.0, false, false, true",
    "3.0, 3.0, false, false, true",
    "3.1, 3.0, false, false, false",
    "2.0, 3.0, true, false, false",
    "2.0, 3.0, false, true, false"
  })
  @DisplayName(
      "a housemate passing the head bows, but not while busy with something else or he is fighting")
  void bows(
      final double distance,
      final double reach,
      final boolean occupied,
      final boolean busy,
      final boolean bows) {
    assertEquals(bows, Deference.bows(distance * distance, reach, occupied, busy));
  }
}
