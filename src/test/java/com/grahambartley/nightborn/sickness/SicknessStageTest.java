package com.grahambartley.nightborn.sickness;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SicknessStageTest {

  @ParameterizedTest(name = "{0} ticks run of {1} days: stage {2}")
  @CsvSource({
    "0, 3, 1, true, false, false, false, false",
    "23999, 3, 1, true, false, false, false, false",
    "24000, 3, 2, true, true, true, false, false",
    "47999, 3, 2, true, true, true, false, false",
    "48000, 3, 3, true, true, true, true, true",
    "71999, 3, 3, true, true, true, true, true",
    "0, 1, 1, true, false, false, false, false",
    "7999, 1, 1, true, false, false, false, false",
    "8000, 1, 2, true, true, true, false, false",
    "16000, 1, 3, true, true, true, true, true",
    "23999, 1, 3, true, true, true, true, true",
    "48000, 1, 3, true, true, true, true, true",
    "0, 2, 1, true, false, false, false, false",
    "16000, 2, 2, true, true, true, false, false",
    "32000, 2, 3, true, true, true, true, true",
    "0, 10, 1, true, false, false, false, false",
    "80000, 10, 2, true, true, true, false, false",
    "239999, 10, 3, true, true, true, true, true"
  })
  @DisplayName(
      "the sickness worsens in three equal stages, nausea from the second and a heartbeat in the"
          + " last")
  void stages(
      final int ticksRun,
      final int days,
      final int stage,
      final boolean hunger,
      final boolean weakness,
      final boolean nausea,
      final boolean slowness,
      final boolean heartbeat) {
    assertEquals(
        new SicknessStage(stage, hunger, weakness, nausea, slowness, heartbeat),
        SicknessStage.of(ticksRun, days));
  }

  @ParameterizedTest(name = "{0} ticks run of {1} days leaves {2}")
  @CsvSource({
    "0, 3, 72000",
    "30000, 3, 42000",
    "30000, 1, 0",
    "23999, 1, 1",
    "-5, 1, 24000",
    "2147483647, 30, 0"
  })
  @DisplayName("time left follows the current length, so a shorter length applies at once")
  void ticksLeft(final int ticksRun, final int days, final int left) {
    assertEquals(left, SicknessStage.ticksLeft(ticksRun, days));
  }

  @ParameterizedTest(name = "{0} days")
  @CsvSource({"1, 24000, 8000", "3, 72000, 24000", "0, 24000, 8000"})
  void totals(final int days, final int ticks, final int stageTicks) {
    assertEquals(ticks, SicknessStage.totalTicks(days));
    assertEquals(stageTicks, SicknessStage.stageTicks(days));
  }
}
