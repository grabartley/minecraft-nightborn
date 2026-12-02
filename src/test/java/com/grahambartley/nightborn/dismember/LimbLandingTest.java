package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LimbLandingTest {

  private static final long LANDS_AT = 100L;

  @ParameterizedTest(name = "here {0}, hold broken {1}, tick {2}: {3}")
  @CsvSource({
    "true, false, 99, WAIT",
    "true, false, 100, LAND",
    "true, false, 140, LAND",
    "true, true, 90, CUT_SHORT",
    "true, true, 100, CUT_SHORT",
    "false, false, 90, DROP",
    "false, true, 100, DROP"
  })
  @DisplayName("a limb lands on its tick, at once when the clip is cut short, never on a body gone")
  void step(
      final boolean here, final boolean broken, final long now, final LimbLanding.Step expected) {
    assertEquals(expected, new LimbLanding(LANDS_AT).step(here, broken, now));
  }
}
