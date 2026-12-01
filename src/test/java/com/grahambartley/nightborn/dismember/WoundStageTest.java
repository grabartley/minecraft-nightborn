package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WoundStageTest {

  @ParameterizedTest(
      name = "cut at 100 bleeding {0} ticks, regrow left {1}, at {2}, vampire {3}: {4}")
  @CsvSource({
    "1200, -1, 150, false, FRESH",
    "1200, -1, 1299, false, FRESH",
    "1200, -1, 1300, false, CLOSED",
    "0, -1, 100, false, CLOSED",
    "400, -1, 150, true, FRESH",
    "400, -1, 9000, true, FRESH",
    "400, 24000, 9000, true, CLOSED",
    "400, 18001, 9000, true, CLOSED",
    "400, 18000, 9000, true, BONE",
    "400, 9700, 9000, true, BONE",
    "400, 9500, 9000, true, FLESH",
    "400, 1, 9000, true, FLESH",
    "400, 9500, 150, false, FRESH",
    "400, 9500, 9000, false, CLOSED"
  })
  @DisplayName(
      "an open wound is fresh, a human's closes over once it stops bleeding, and one that is"
          + " growing back shows closed, then bone, then flesh")
  void stage(
      final int bleedTicks,
      final int left,
      final long now,
      final boolean vampire,
      final WoundStage expected) {
    final LostPart lost =
        new LostPart(
            LimbCondition.MISSING,
            100L,
            bleedTicks,
            left < 0 ? Optional.empty() : Optional.of(new Regrow(left, 24_000)));
    assertEquals(expected, WoundStage.of(lost, now, vampire, RegrowStages.DEFAULT));
  }
}
