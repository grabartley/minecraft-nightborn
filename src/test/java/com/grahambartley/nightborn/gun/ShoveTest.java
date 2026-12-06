package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ShoveTest {

  @ParameterizedTest(name = "{0} blocks")
  @CsvSource({"0.3", "0.6", "1.5", "0"})
  @DisplayName("a push slides a body on the ground the asked distance before friction stops it")
  void slidesTheDistance(final double blocks) {
    double speed = Shove.speed(blocks);
    double travelled = 0.0;
    for (int tick = 0; tick < 200; tick++) {
      travelled += speed;
      speed *= Shove.GROUND_DRAG;
    }
    assertEquals(blocks, travelled, 1.0E-6);
  }

  @ParameterizedTest(name = "heading ({0}, {1}, {2})")
  @CsvSource({"1, 0, 0", "0, 5, 1", "-3, -2, 4", "0, 1, 0"})
  @DisplayName("a push is level and along the heading, and straight up pushes nothing")
  void level(final double x, final double y, final double z) {
    final Vec3d push = Shove.along(new Vec3d(x, y, z), 1.5);
    assertEquals(0.0, push.y);
    if (x == 0 && z == 0) {
      assertEquals(Vec3d.ZERO, push);
    } else {
      assertEquals(Shove.speed(1.5), push.length(), 1.0E-9);
      assertEquals(Math.signum(x), Math.signum(push.x));
      assertEquals(Math.signum(z), Math.signum(push.z));
    }
  }
}
