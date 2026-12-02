package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StillHoldTest {

  private static final Vec3d FROM = new Vec3d(10.0, 64.0, -3.0);

  @ParameterizedTest(name = "moved ({0}, {1}, {2}), hurt time {3} then {4}: broken {5}")
  @CsvSource({
    "0, 0, 0, 0, 0, false",
    "0.3, 0, 0.3, 0, 0, false",
    "0.5, 0, 0, 0, 0, false",
    "0.51, 0, 0, 0, 0, true",
    "0, 0.6, 0, 0, 0, true",
    "0, 0, -2, 0, 0, true",
    "0, 0, 0, 0, 10, true",
    "0, 0, 0, 8, 7, false",
    "0, 0, 0, 8, 0, false",
    "0, 0, 0, 3, 10, true"
  })
  @DisplayName("a hold breaks on a move past half a block or a new blow, not on an old one")
  void broken(
      final double x,
      final double y,
      final double z,
      final int hurtAtStart,
      final int hurtNow,
      final boolean broken) {
    assertEquals(broken, new StillHold(FROM, hurtAtStart).breaksOn(FROM.add(x, y, z), hurtNow));
  }

  @Test
  @DisplayName("a blow that fades and a second blow that follows it breaks the hold once more")
  void aLaterBlowStillCounts() {
    final StillHold hold = new StillHold(FROM, 9);
    assertFalse(hold.breaksOn(FROM, 8));
    assertFalse(hold.breaksOn(FROM, 0));
    assertTrue(hold.breaksOn(FROM, 10));
  }
}
