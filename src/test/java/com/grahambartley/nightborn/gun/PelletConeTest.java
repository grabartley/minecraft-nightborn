package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PelletConeTest {

  @ParameterizedTest(name = "cone {0}, Steady Hand {1}: {2}")
  @CsvSource({"8, 0, 8.0", "8, 1, 7.2", "14, 3, 9.8", "10, 10, 0.0", "10, 12, 0.0", "8, -1, 8.0"})
  @DisplayName("each level of Steady Hand narrows the cone by a tenth")
  void steadyHand(final int cone, final int level, final double expected) {
    assertEquals(expected, PelletCone.halfAngle(cone, level), 1.0E-9);
  }

  @ParameterizedTest(name = "aim ({0}, {1}, {2}), cone {3}, spread {4}, turn {5}")
  @CsvSource({
    "0, 0, 1, 8, 0.0, 0.0",
    "0, 0, 1, 8, 1.0, 0.0",
    "0, 0, 1, 8, 1.0, 0.5",
    "1, 0, 0, 14, 0.7, 0.3",
    "0, 1, 0, 14, 1.0, 0.9",
    "0.3, -0.2, -1, 8, 0.4, 0.75"
  })
  @DisplayName("every pellet leaves inside the cone, a full spread sits on its rim")
  void insideTheCone(
      final double x,
      final double y,
      final double z,
      final double cone,
      final double spread,
      final double turn) {
    final Vec3d aim = new Vec3d(x, y, z);
    final Vec3d pellet = PelletCone.pellet(aim, cone, spread, turn);
    final double off =
        Math.toDegrees(Math.acos(Math.clamp(pellet.dotProduct(aim.normalize()), -1.0, 1.0)));
    assertEquals(1.0, pellet.length(), 1.0E-9);
    assertTrue(off <= cone + 1.0E-6);
    if (spread >= 1.0) {
      assertEquals(cone, off, 1.0E-6);
    }
  }

  @ParameterizedTest(name = "at ({0}, {1}, {2}), radius {3}: {4}")
  @CsvSource({
    "0, 0, 5, 0.3, true",
    "1, 0, 5, 0.3, true",
    "3, 0, 5, 0.3, false",
    "1.3, 0, 8, 0.3, true",
    "0, 0, 9, 0.3, false",
    "0, 0, 8.2, 0.3, true",
    "0, 0, -3, 0.3, false",
    "0.2, 0, 0.1, 0.3, true"
  })
  @DisplayName("a body is in the cone when any of it is within the angle and the reach")
  void bodyInCone(
      final double x, final double y, final double z, final double radius, final boolean inside) {
    assertEquals(
        inside,
        PelletCone.inside(Vec3d.ZERO, new Vec3d(0, 0, 1), 14.0, new Vec3d(x, y, z), radius, 8.0));
  }
}
