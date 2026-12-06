package com.grahambartley.nightborn.client.censer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.trick.TrickForm;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CenserAirSwingTest {

  @ParameterizedTest(name = "{0}, lit {1}, aimed at {2}: sends {3}")
  @CsvSource({
    "LONG, true, MISS, true",
    "LONG, true, BLOCK, false",
    "LONG, true, NONE, false",
    "SHORT, true, MISS, false",
    "LONG, false, MISS, false"
  })
  @DisplayName(
      "only a let-out, lit censer swung at the air tells the server, since a hit already does")
  void sends(final TrickForm form, final boolean lit, final String aimed, final boolean sends) {
    final HitResult target =
        switch (aimed) {
          case "MISS" ->
              net.minecraft.util.hit.BlockHitResult.createMissed(
                  Vec3d.ZERO, Direction.UP, BlockPos.ORIGIN);
          case "BLOCK" ->
              new net.minecraft.util.hit.BlockHitResult(
                  Vec3d.ZERO, Direction.UP, BlockPos.ORIGIN, false);
          default -> null;
        };
    assertEquals(sends, CenserAirSwing.sends(form, lit, target));
  }
}
