package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SteadinessTest {

  @ParameterizedTest(name = "speed {0}, on ground {1}, hurt {2} ticks ago: {3}")
  @CsvSource({
    "0, true, 100, false",
    "0.2, true, 100, true",
    "0, false, 100, true",
    "0, true, 5, true",
    "0, true, 20, false",
    "0.01, true, 100, false"
  })
  @DisplayName("moving, jumping or a fresh hurt shakes the aim")
  void shaken(
      final double speed, final boolean onGround, final int sinceHurt, final boolean shaken) {
    assertEquals(shaken, Steadiness.shaken(speed, onGround, sinceHurt, 20));
  }

  @ParameterizedTest(name = "still {0} ticks, settle {1}: {2}")
  @CsvSource({"0, 10, 1.0", "5, 10, 0.5", "10, 10, 0.0", "30, 10, 0.0", "1, 0, 0.0"})
  @DisplayName("the aim settles evenly over the settle time")
  void shakenShare(final long still, final int settle, final double share) {
    assertEquals(share, Steadiness.shakenShare(still, settle), 1.0E-9);
  }

  @ParameterizedTest(name = "shaken {0}, Steady Hand {1}: {2}")
  @CsvSource({
    "0, 0, 1.0",
    "1, 0, 6.0",
    "0.5, 0, 3.5",
    "1, 1, 4.75",
    "1, 2, 3.5",
    "1, 3, 2.25",
    "1, 4, 1.0",
    "1, -1, 6.0"
  })
  @DisplayName(
      "spread runs from 1 to 6 degrees, and each Steady Hand level takes a quarter of the shake")
  void spread(final double shakenShare, final int steadyHand, final float spread) {
    assertEquals(spread, Steadiness.spread(1, 6, shakenShare, steadyHand), 1.0E-5F);
  }
}
