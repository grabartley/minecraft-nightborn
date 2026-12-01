package com.grahambartley.nightborn.moment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class MomentStanceTest {

  static final double NEAR = 1.0E-4;

  @ParameterizedTest(name = "officiant at {0}, {1} -> yaw {2}")
  @CsvSource({"0, 5, 0", "-5, 0, 90", "0, -5, 180", "5, 0, -90", "5, 5, -45", "0, 0, 33"})
  @DisplayName(
      "the subject turns to face the officiant, and keeps their facing when on the same spot")
  void yawToward(final double x, final double z, final float yaw) {
    assertEquals(
        0.0F,
        MathHelper.wrapDegrees(
            yaw - MomentStance.yawToward(Vec3d.ZERO, new Vec3d(x, 0.0, z), 33.0F)),
        1.0E-3F);
  }

  @ParameterizedTest(name = "facing {0} at {1} blocks -> {2}, {3}, officiant yaw {4}")
  @CsvSource({
    "0, 1.5, 0, 1.5, 180",
    "90, 1.5, -1.5, 0, -90",
    "180, 2, 0, -2, 0",
    "-90, 1, 1, 0, 90"
  })
  @DisplayName("the officiant stands a set distance in front and faces back")
  void at(
      final float facing,
      final double distance,
      final double x,
      final double z,
      final float officiantYaw) {
    final MomentStance.Place place = MomentStance.at(new Vec3d(10.0, 64.0, 10.0), facing, distance);
    assertEquals(10.0 + x, place.spot().x, NEAR);
    assertEquals(64.0, place.spot().y, NEAR);
    assertEquals(10.0 + z, place.spot().z, NEAR);
    assertEquals(0.0F, MathHelper.wrapDegrees(facing - place.subjectYaw()), 1.0E-3F);
    assertEquals(0.0F, MathHelper.wrapDegrees(officiantYaw - place.officiantYaw()), 1.0E-3F);
  }

  @ParameterizedTest(name = "choice {0} is turned {1} degrees from the officiant")
  @CsvSource({"0, 0", "1, 45", "2, -45", "3, 90", "4, -90", "5, 135", "6, -135", "7, 180"})
  @DisplayName(
      "the stance where the officiant already stands is tried first, then ever wider turns")
  void around(final int choice, final float turned) {
    final List<MomentStance.Place> places =
        MomentStance.around(Vec3d.ZERO, new Vec3d(0.0, 0.0, 3.0), 0.0F, 1.5);
    assertEquals(MomentStance.BEARINGS, places.size());
    assertEquals(0.0F, MathHelper.wrapDegrees(turned - places.get(choice).subjectYaw()), 1.0E-3F);
    assertEquals(1.5, places.get(choice).spot().length(), NEAR);
  }

  @ParameterizedTest(name = "first free choice {0} -> turned {1}")
  @CsvSource({"0, 0", "1, 45", "4, -90", "7, 180"})
  @DisplayName("the first stance that fits is taken")
  void find(final int firstFree, final float turned) {
    final List<MomentStance.Place> places =
        MomentStance.around(Vec3d.ZERO, new Vec3d(0.0, 0.0, 3.0), 0.0F, 1.5);
    final MomentStance.Place found =
        MomentStance.find(
                Vec3d.ZERO,
                new Vec3d(0.0, 0.0, 3.0),
                0.0F,
                1.5,
                place -> places.indexOf(place) >= firstFree)
            .orElseThrow();
    assertEquals(0.0F, MathHelper.wrapDegrees(turned - found.subjectYaw()), 1.0E-3F);
  }

  @ParameterizedTest(name = "at {0} blocks")
  @ValueSource(doubles = {1.0, 1.29, 3.0})
  @DisplayName("no stance is found when nowhere fits")
  void findsNothing(final double distance) {
    assertTrue(
        MomentStance.find(Vec3d.ZERO, new Vec3d(0.0, 0.0, 3.0), 0.0F, distance, place -> false)
            .isEmpty());
  }

  @ParameterizedTest(name = "feet at y {0}")
  @ValueSource(doubles = {0.0, 64.0, 64.5, -12.0})
  @DisplayName("the floor checked is a thin slab right under the officiant's feet")
  void floor(final double feet) {
    final Box body = new Box(-0.3, feet, -0.3, 0.3, feet + 1.8, 0.3);
    final Box floor = MomentStance.floor(body);
    assertEquals(feet, floor.maxY, NEAR);
    assertEquals(feet - MomentStance.FLOOR_DEPTH, floor.minY, NEAR);
    assertEquals(body.minX, floor.minX, NEAR);
    assertEquals(body.maxX, floor.maxX, NEAR);
    assertEquals(body.minZ, floor.minZ, NEAR);
    assertEquals(body.maxZ, floor.maxZ, NEAR);
  }
}
