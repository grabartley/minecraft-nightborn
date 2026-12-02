package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StillHoldTest {

  @ParameterizedTest(name = "moved ({0}, {1}, {2}), hurt {3}: broken {4}")
  @CsvSource({
    "0, 0, 0, false, false",
    "0.3, 0, 0.3, false, false",
    "0.5, 0, 0, false, false",
    "0.51, 0, 0, false, true",
    "0, 0.6, 0, false, true",
    "0, 0, -2, false, true",
    "0, 0, 0, true, true"
  })
  @DisplayName("a hold breaks when the body moves more than half a block or is hurt")
  void broken(
      final double x, final double y, final double z, final boolean hurt, final boolean broken) {
    final Vec3d from = new Vec3d(10.0, 64.0, -3.0);
    assertEquals(broken, StillHold.broken(from, from.add(x, y, z), hurt));
  }
}
