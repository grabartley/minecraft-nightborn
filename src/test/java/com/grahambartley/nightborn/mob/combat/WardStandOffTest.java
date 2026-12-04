package com.grahambartley.nightborn.mob.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WardStandOffTest {

  @ParameterizedTest(name = "raised {0}, sees {1}, {2} blocks, reach {3}: backs off {4}")
  @CsvSource({
    "true, true, 4.0, 8.0, true",
    "true, true, 7.9, 8.0, true",
    "true, true, 8.0, 8.0, false",
    "false, true, 4.0, 8.0, false",
    "true, false, 4.0, 8.0, false",
    "true, true, 4.0, 0.0, false"
  })
  @DisplayName("a vampire backs off a raised crucifix it can see until it is out of reach")
  void backsOff(
      final boolean raised,
      final boolean sees,
      final double distance,
      final double reach,
      final boolean backs) {
    assertEquals(backs, WardStandOff.backsOff(raised, sees, distance, reach));
  }

  @ParameterizedTest(name = "raised {0}, sees {1}, {2} away, range {3}, stand-off {4}: {5}")
  @CsvSource({
    "true, true, 7.0, 6.0, 2, true",
    "true, true, 8.5, 6.0, 2, false",
    "true, false, 3.0, 6.0, 2, false",
    "false, true, 3.0, 6.0, 2, false",
    "true, true, 3.0, 6.0, 0, false"
  })
  @DisplayName(
      "a vampire, mob or player-like, wards off a raised crucifix it sees within range and stand-off")
  void wards(
      final boolean raised,
      final boolean sees,
      final double distance,
      final double range,
      final int standOff,
      final boolean wards) {
    assertEquals(wards, WardStandOff.wards(raised, sees, distance, range, standOff));
  }

  @ParameterizedTest(name = "range {0}, stand-off {1}: {2}")
  @CsvSource({"6.0, 2, 8.0", "6.0, 0, 0.0", "10.0, 3, 13.0"})
  @DisplayName("it stands off just past the ward's range, and a stage with none never does")
  void reach(final double range, final int standOff, final double reach) {
    assertEquals(reach, WardStandOff.reach(range, standOff), 1.0E-9);
  }

  @ParameterizedTest(name = "holder {0},{1} vampire {2},{3} -> {4},{5}")
  @CsvSource({
    "0, 0, 3, 0, 8, 0",
    "0, 0, 0, -2, 0, -8",
    "10, 10, 13, 14, 14.8, 16.4",
    "0, 0, 0, 0, 8, 0"
  })
  @DisplayName("the spot lies straight away from the holder, at the reach")
  void spot(
      final double hx,
      final double hz,
      final double vx,
      final double vz,
      final double sx,
      final double sz) {
    final Vec3d spot = WardStandOff.spot(new Vec3d(hx, 64, hz), new Vec3d(vx, 70, vz), 8.0);
    assertEquals(sx, spot.x, 1.0E-9);
    assertEquals(sz, spot.z, 1.0E-9);
    assertEquals(70.0, spot.y, 1.0E-9);
  }
}
