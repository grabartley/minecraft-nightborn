package com.grahambartley.nightborn.mob.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class NearerFoeTest {

  private static List<Double> distances(final String spec) {
    return spec.isBlank()
        ? List.of()
        : Arrays.stream(spec.split(" ")).map(Double::parseDouble).toList();
  }

  @ParameterizedTest(name = "target at {0}, others [{1}], nearer by {2}, busy {3}: {4}")
  @CsvSource({
    "8, '', 2, false, -1",
    "8, '7', 2, false, -1",
    "8, '6', 2, false, -1",
    "8, '5.9', 2, false, 0",
    "8, '9 3 4', 2, false, 1",
    "8, '3', 2, true, -1",
    "8, '3', 0, false, -1",
    "3, '0.5', 2, false, 0",
    "10, '7 7.5', 4, false, -1"
  })
  @DisplayName(
      "a vampire turns to a foe only when it is nearer by more than the stage's margin and it is"
          + " free to turn")
  void nearer(
      final double current,
      final String others,
      final int nearerBy,
      final boolean busy,
      final int picked) {
    assertEquals(
        picked < 0 ? OptionalInt.empty() : OptionalInt.of(picked),
        NearerFoe.nearer(current, distances(others), nearerBy, busy));
  }

  @ParameterizedTest(name = "winding up {0}, swinging {1}, held {2}: busy {3}")
  @CsvSource({
    "false, false, false, false",
    "true, false, false, true",
    "false, true, false, true",
    "false, false, true, true",
    "true, true, true, true"
  })
  @DisplayName("winding up a power, a swing or a hold keeps a vampire on its target")
  void busy(
      final boolean windingUp, final boolean swinging, final boolean held, final boolean busy) {
    assertEquals(busy, NearerFoe.busy(windingUp, swinging, held));
  }
}
