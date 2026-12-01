package com.grahambartley.nightborn.mob.court;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EscortTest {

  @ParameterizedTest(name = "head alive {0}, out {1}: released {2}")
  @CsvSource({"true, true, false", "true, false, true", "false, true, true", "false, false, true"})
  @DisplayName("an escort stays with the head while he hunts and is let go when he is home or gone")
  void released(final boolean alive, final boolean out, final boolean released) {
    assertEquals(released, Escort.released(alive, out));
  }

  @ParameterizedTest(name = "{0} blocks behind, within {1}: closes up {2}")
  @CsvSource({"7.0, 6.0, true", "6.0, 6.0, false", "2.0, 6.0, false"})
  @DisplayName("an escort that falls behind the head closes up on him")
  void closesUp(final double distance, final double within, final boolean closes) {
    assertEquals(closes, Escort.closesUp(distance * distance, within));
  }
}
