package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SweepGuardTest {

  @ParameterizedTest(name = "sweeping edge {0}, never sweeps {1}: refused {2}")
  @CsvSource({
    "true, true, true",
    "true, false, false",
    "false, true, false",
    "false, false, false"
  })
  @DisplayName("only Sweeping Edge, and only on a blade that never sweeps, is refused")
  void refuses(final boolean sweepingEdge, final boolean neverSweeps, final boolean refused) {
    assertEquals(refused, SweepGuard.refuses(sweepingEdge, neverSweeps));
  }
}
