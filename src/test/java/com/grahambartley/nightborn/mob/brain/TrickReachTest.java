package com.grahambartley.nightborn.mob.brain;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TrickReachTest {

  @ParameterizedTest(name = "carried {0}, distance {1}")
  @CsvSource({"false, 3.0", "true, NaN"})
  @DisplayName("reach facts are missing without a trick weapon, and target facts without a target")
  void missing(final boolean carried, final double distance) {
    final TrickReach reach = new TrickReach(carried, false, 3.0, 4.5, distance);
    assertTrue(Double.isNaN(reach.pastShortReach()));
    assertTrue(Double.isNaN(reach.inLongReach()));
    assertTrue(carried || Double.isNaN(reach.longFormFlag()));
  }
}
