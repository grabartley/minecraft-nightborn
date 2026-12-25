package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MusketoonAimTest {

  @ParameterizedTest(name = "body at ({0}, {1}, {2}) of radius {3}: in the cone {4}")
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
  @DisplayName("a hunter holds fire while an ally's body touches its cone within reach")
  void inside(
      final double x, final double y, final double z, final double radius, final boolean inside) {
    assertEquals(
        inside,
        MusketoonAim.inside(
            Vec3d.ZERO, new Vec3d(0.0, 0.0, 1.0), 14.0, new Vec3d(x, y, z), radius, 8.0));
  }
}
