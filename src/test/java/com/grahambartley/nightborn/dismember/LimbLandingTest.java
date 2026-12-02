package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LimbLandingTest {

  private static final long LANDS_AT = 100L;

  @ParameterizedTest(name = "here {0}, moved {1}, hurt {2}, tick {3}: {4}")
  @CsvSource({
    "true, 0, false, 99, WAIT",
    "true, 0.4, false, 99, WAIT",
    "true, 0, false, 100, LAND",
    "true, 0, false, 140, LAND",
    "true, 1, false, 90, CUT_SHORT",
    "true, 0, true, 90, CUT_SHORT",
    "true, 1, false, 100, CUT_SHORT",
    "false, 0, false, 90, DROP",
    "false, 1, true, 100, DROP"
  })
  @DisplayName("a limb lands on its tick, at once when the clip is cut short, never on a body gone")
  void step(
      final boolean here,
      final double moved,
      final boolean hurt,
      final long now,
      final LimbLanding.Step expected) {
    final LimbLanding landing = new LimbLanding(Vec3d.ZERO, LANDS_AT);
    assertEquals(expected, landing.step(here, new Vec3d(moved, 0.0, 0.0), hurt, now));
  }
}
