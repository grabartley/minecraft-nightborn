package com.grahambartley.nightborn.mob.court;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GuardingTest {

  @ParameterizedTest(name = "stranger {0} blocks from the head, notice {1}: guards {2}")
  @CsvSource({"5.0, 12.0, true", "12.0, 12.0, true", "12.5, 12.0, false"})
  @DisplayName("housemates close on the head only while a stranger is near him")
  void guards(final double distance, final double notice, final boolean guards) {
    assertEquals(guards, Guarding.guards(distance * distance, notice));
  }

  @ParameterizedTest(name = "head {0},{1}, stranger {2},{3},{4}, reach {5}: {6},{7}")
  @CsvSource({
    "0, 0, 10, 5, 0, 2.5, 2.5, 0",
    "0, 0, -10, 70, 0, 2.0, -2.0, 0",
    "4, 4, 4, 0, 8, 3.0, 4, 7",
    "1, 1, 1, 9, 1, 2.0, 1, 1"
  })
  @DisplayName("a guard stands between the head and the stranger, at the head's side")
  void spot(
      final double headX,
      final double headZ,
      final double strangerX,
      final double strangerY,
      final double strangerZ,
      final double reach,
      final double x,
      final double z) {
    final Vec3d spot =
        Guarding.spot(
            new Vec3d(headX, 64, headZ), new Vec3d(strangerX, strangerY, strangerZ), reach, 0);
    assertEquals(x, spot.x, 1.0E-9);
    assertEquals(64.0, spot.y, 1.0E-9);
    assertEquals(z, spot.z, 1.0E-9);
  }

  @ParameterizedTest(name = "seed {0}: flank {1}")
  @CsvSource({"0, -1", "1, 0", "2, 1", "3, -1", "-1, 1"})
  @DisplayName("guards spread over three flanks instead of crowding one spot")
  void flank(final int seed, final int flank) {
    assertEquals(flank, Guarding.flank(seed));
  }

  @ParameterizedTest(name = "flank {0}: {1},{2}")
  @CsvSource({"-1, 1.532, 1.286", "0, 2.0, 0.0", "1, 1.532, -1.286"})
  @DisplayName("a flanking guard stands at the same reach from the head, turned to one side")
  void flanked(final int flank, final double x, final double z) {
    final Vec3d spot = Guarding.spot(Vec3d.ZERO, new Vec3d(10, 0, 0), 2.0, flank);
    assertEquals(x, spot.x, 1.0E-3);
    assertEquals(z, spot.z, 1.0E-3);
  }
}
