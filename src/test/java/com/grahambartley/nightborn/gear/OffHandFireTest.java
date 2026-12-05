package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OffHandFireTest {

  @ParameterizedTest(name = "ranged {0}, busy {1}, spectating {2}: fires {3}")
  @CsvSource({
    "true, false, false, true",
    "true, true, false, false",
    "true, false, true, false",
    "false, false, false, false"
  })
  @DisplayName("the key only works a ranged weapon in the off hand of a free hand")
  void fires(
      final boolean ranged, final boolean busy, final boolean spectating, final boolean fires) {
    assertEquals(fires, OffHandFire.fires(ranged, busy, spectating));
  }
}
