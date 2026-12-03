package com.grahambartley.nightborn.movement;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SpeedSmootherTest {

  private static final double EPSILON = 1.0E-9;

  @ParameterizedTest(name = "first sample {0} -> {1}")
  @CsvSource({"0.0, 0.0", "0.4, 0.4", "-0.3, 0.0"})
  @DisplayName("the first sample is taken as it is, never below zero")
  void firstSample(final double sample, final double expected) {
    final SpeedSmoother smoother = new SpeedSmoother();
    assertEquals(SpeedSmoother.Sample.FRESH, smoother.observe(0L, sample));
    assertEquals(expected, smoother.speed(), EPSILON);
  }

  @ParameterizedTest(name = "after {0} ticks of 1.0 -> {1}")
  @CsvSource({"1, 0.25", "2, 0.4375", "3, 0.578125"})
  @DisplayName("later samples ease the speed a quarter of the way each tick")
  void eases(final int ticks, final double expected) {
    final SpeedSmoother smoother = new SpeedSmoother();
    smoother.observe(0L, 0.0);
    for (int tick = 1; tick <= ticks; tick++) {
      assertEquals(SpeedSmoother.Sample.SMOOTHED, smoother.observe(tick, 1.0));
    }
    assertEquals(expected, smoother.speed(), EPSILON);
  }

  @ParameterizedTest(name = "{0} samples in one tick")
  @CsvSource({"2", "6"})
  @DisplayName("more samples in the same tick are ignored")
  void repeats(final int samples) {
    final SpeedSmoother smoother = new SpeedSmoother();
    smoother.observe(0L, 0.0);
    smoother.observe(1L, 1.0);
    for (int sample = 1; sample < samples; sample++) {
      assertEquals(SpeedSmoother.Sample.REPEAT, smoother.observe(1L, 0.0));
    }
    assertEquals(0.25, smoother.speed(), EPSILON);
  }

  @ParameterizedTest(name = "gap {0} -> {1}")
  @CsvSource({"20, SMOOTHED", "21, FRESH", "400, FRESH"})
  @DisplayName("a long gap starts fresh from the new sample")
  void stale(final long gap, final SpeedSmoother.Sample expected) {
    final SpeedSmoother smoother = new SpeedSmoother();
    smoother.observe(0L, 0.0);
    assertEquals(expected, smoother.observe(gap, 1.0));
  }
}
