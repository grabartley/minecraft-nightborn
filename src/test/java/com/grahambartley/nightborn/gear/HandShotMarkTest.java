package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HandShotMarkTest {

  @ParameterizedTest(name = "now at ({0}, {1}, {2}): gravity {3}")
  @CsvSource({
    "0, 64, 0, 0.0",
    "12, 64, 0, 0.0",
    "0, 64, 13, 0.2",
    "8, 73, 8, 0.2",
    "-5, 60, 5, 0.0"
  })
  @DisplayName("the mark measures the flight from where the bolt left the bow")
  void gravity(final double x, final double y, final double z, final double gravity) {
    final HandShotMark mark = HandShotMark.at(new Vec3d(0.0, 64.0, 0.0), 12);
    assertEquals(gravity, mark.gravity(new Vec3d(x, y, z)), 1.0E-6);
  }
}
