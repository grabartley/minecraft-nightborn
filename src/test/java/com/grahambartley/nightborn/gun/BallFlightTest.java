package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BallFlightTest {

  @ParameterizedTest(name = "{0} blocks: {1}")
  @CsvSource({"0, 9", "16, 9", "24, 4.5", "28, 2.25", "32, 0", "50, 0"})
  @DisplayName("a ball hits full to its true range and falls to nothing when spent")
  void damage(final double travelled, final double damage) {
    assertEquals(damage, BallFlight.damage(travelled, 9, 16, 32), 1.0E-9);
  }

  @ParameterizedTest(name = "{0} blocks of {1}: {2}")
  @CsvSource({"31.9, 32, false", "32, 32, true", "40, 32, true", "0, 2, false"})
  @DisplayName("a ball is spent at the spent range")
  void spent(final double travelled, final int spentBlocks, final boolean spent) {
    assertEquals(spent, BallFlight.spent(travelled, spentBlocks));
  }

  @ParameterizedTest(name = "{0} at speed {1}")
  @CsvSource({"9, 5", "4.5, 5", "1, 5", "9, 3.2"})
  @DisplayName("the damage per speed rounds back up to the ball's damage, never over it")
  void perSpeed(final double damage, final double speed) {
    assertEquals(
        (int) Math.ceil(damage), (int) Math.ceil(speed * BallFlight.perSpeed(damage, speed)));
  }

  @ParameterizedTest(name = "{0} at speed {1}: {2}")
  @CsvSource({"0, 5, 0", "-1, 5, 0", "4, 0, 3.9999"})
  @DisplayName("no damage stays none, and a still ball keeps its damage")
  void perSpeedEdges(final double damage, final double speed, final double per) {
    assertEquals(per, BallFlight.perSpeed(damage, speed), 1.0E-9);
  }
}
