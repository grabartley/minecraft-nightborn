package com.grahambartley.nightborn.mob.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FreeSpotTest {

  private static List<Vec3d> spots(final String spec) {
    return spec.isBlank()
        ? List.of()
        : Arrays.stream(spec.split(";"))
            .map(point -> point.split(" "))
            .map(xz -> new Vec3d(Double.parseDouble(xz[0]), 0.0, Double.parseDouble(xz[1])))
            .toList();
  }

  @ParameterizedTest(name = "mates [{0}], gap {1}: crowded {2}")
  @CsvSource({
    "'', 1, false",
    "'0.5 0', 1, true",
    "'1 0', 1, false",
    "'0.6 0.6', 1, true",
    "'0.5 0', 0, false",
    "'3 0;0.2 0', 1, true"
  })
  @DisplayName("a vampire is crowded when a housemate on the same foe stands within a block")
  void crowded(final String mates, final double gap, final boolean crowded) {
    assertEquals(crowded, FreeSpot.crowded(Vec3d.ZERO, spots(mates), gap));
  }

  @ParameterizedTest(name = "open [{0}], mates [{1}]: {2}")
  @CsvSource({
    "'', '0.5 0', ''",
    "'1 1;-2 0', '1 0.5', '-2 0'",
    "'3 0;0.5 0.5', '5 5', '0.5 0.5'",
    "'0.2 0', '0 0', ''"
  })
  @DisplayName("a crowded vampire takes the nearest open spot clear of every housemate")
  void pick(final String open, final String mates, final String picked) {
    final Optional<Vec3d> spot = FreeSpot.pick(Vec3d.ZERO, spots(open), spots(mates), 1.0);
    assertEquals(picked.isBlank() ? Optional.empty() : Optional.of(spots(picked).getFirst()), spot);
  }

  @ParameterizedTest(name = "radius {0}")
  @CsvSource({"1.0", "1.5", "2.0"})
  @DisplayName("the ring offers eight spots, all at the same distance from the foe")
  void ring(final double radius) {
    final Vec3d around = new Vec3d(4.0, 64.0, -2.0);
    final List<Vec3d> ring = FreeSpot.ring(around, radius);
    assertEquals(FreeSpot.RING, ring.size());
    assertTrue(
        ring.stream().allMatch(spot -> Math.abs(FreeSpot.flat(around, spot) - radius) < 1.0E-9));
    assertTrue(ring.stream().allMatch(spot -> spot.y == around.y));
  }
}
