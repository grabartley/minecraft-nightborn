package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RegrowStagesTest {

  @ParameterizedTest(name = "closed until {0}, bone until {1}, left {2} of 100: {3}")
  @CsvSource({
    "0.25, 0.6, 100, CLOSED",
    "0.25, 0.6, 76, CLOSED",
    "0.25, 0.6, 75, BONE",
    "0.25, 0.6, 41, BONE",
    "0.25, 0.6, 39, FLESH",
    "0.25, 0.6, 1, FLESH",
    "0.0, 0.0, 100, FLESH",
    "0.5, 0.5, 50, FLESH",
    "1.0, 1.0, 1, CLOSED"
  })
  @DisplayName("the wound shows closed, then bone, then flesh, as shares of the time pass")
  void stage(
      final float closedUntil, final float boneUntil, final int left, final WoundStage expected) {
    assertEquals(expected, new RegrowStages(closedUntil, boneUntil).stage(new Regrow(left, 100)));
  }

  @ParameterizedTest(name = "closed until {0}, bone until {1}")
  @CsvSource({"0.7, 0.6", "1.0, 0.0"})
  @DisplayName("a bone stage that ends before it starts is refused")
  void refusesBackwards(final float closedUntil, final float boneUntil) {
    assertTrue(RegrowStages.check(new RegrowStages(closedUntil, boneUntil)).isError());
  }
}
