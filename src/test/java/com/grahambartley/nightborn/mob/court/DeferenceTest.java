package com.grahambartley.nightborn.mob.court;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DeferenceTest {

  @ParameterizedTest(name = "{0} blocks within {1}, cooled {2}, settled {3}, head busy {4}: {5}")
  @CsvSource({
    "2.0, 3.0, true, false, false, true",
    "3.0, 3.0, true, false, false, true",
    "3.1, 3.0, true, false, false, false",
    "2.0, 3.0, false, false, false, false",
    "2.0, 3.0, true, true, false, false",
    "2.0, 3.0, true, false, true, false"
  })
  @DisplayName(
      "a housemate passing the head bows once, but not while seated, talking or he is fighting")
  void bows(
      final double distance,
      final double reach,
      final boolean cooled,
      final boolean settled,
      final boolean busy,
      final boolean bows) {
    assertEquals(bows, Deference.bows(distance * distance, reach, cooled, settled, busy));
  }
}
