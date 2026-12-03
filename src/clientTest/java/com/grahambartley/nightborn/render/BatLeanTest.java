package com.grahambartley.nightborn.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.batform.BatFlightModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BatLeanTest {

  private static final double EPSILON = 1.0E-9;
  private static final double SETTLED = 1.0E-4;

  @ParameterizedTest(name = "aloft {0} at {1} -> {2}")
  @CsvSource({
    "true, 0.0, 0.0",
    "true, 0.35, 0.5",
    "true, 0.4, 0.5714285714",
    "true, 0.7, 1.0",
    "true, 0.91, 1.0",
    "false, 0.4, 0.0",
    "false, 0.07, 0.0",
    "true, -0.2, 0.0"
  })
  @DisplayName("a flying bat leans more the faster it goes, up to a full lean at a sprint")
  void leansWithSpeed(final boolean aloft, final double speed, final double expected) {
    assertEquals(expected, new BatLean().observe(0L, aloft, speed), EPSILON);
  }

  @ParameterizedTest(name = "after {0} ticks -> {1}")
  @CsvSource({"1, 0.75", "2, 0.5625", "4, 0.31640625", "40, 0.0"})
  @DisplayName("a landing bat eases out of its lean rather than snapping upright")
  void easesOut(final int ticks, final double expected) {
    final BatLean lean = new BatLean();
    lean.observe(0L, true, BatFlightModel.SPRINT_SPEED);
    double amount = 1.0;
    for (int tick = 1; tick <= ticks; tick++) {
      amount = lean.observe(tick, false, 0.0);
    }
    assertEquals(expected, amount, SETTLED);
  }

  @ParameterizedTest(name = "after {0} ticks -> {1}")
  @CsvSource({"1, 0.25", "2, 0.4375", "40, 1.0"})
  @DisplayName("a bat eases into its lean as it picks up speed")
  void easesIn(final int ticks, final double expected) {
    final BatLean lean = new BatLean();
    lean.observe(0L, true, 0.0);
    double amount = 0.0;
    for (int tick = 1; tick <= ticks; tick++) {
      amount = lean.observe(tick, true, BatFlightModel.SPRINT_SPEED);
    }
    assertEquals(expected, amount, SETTLED);
  }

  @ParameterizedTest(name = "frames {0}")
  @CsvSource({"2", "5"})
  @DisplayName("several frames in one tick count that tick once")
  void oncePerTick(final int frames) {
    final BatLean lean = new BatLean();
    lean.observe(0L, true, 0.0);
    double amount = 0.0;
    for (int frame = 0; frame < frames; frame++) {
      amount = lean.observe(1L, true, BatFlightModel.SPRINT_SPEED);
    }
    assertEquals(0.25, amount, EPSILON);
  }

  @ParameterizedTest(name = "gap {0} ticks -> {1}")
  @CsvSource({"20, 0.25", "21, 1.0", "500, 1.0"})
  @DisplayName("a bat seen again after a while takes its lean straight from its speed")
  void staleStartsFresh(final long gap, final double expected) {
    final BatLean lean = new BatLean();
    lean.observe(0L, true, 0.0);
    assertEquals(expected, lean.observe(gap, true, BatFlightModel.SPRINT_SPEED), EPSILON);
  }
}
