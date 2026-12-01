package com.grahambartley.nightborn.mob.court;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.mob.ShippedClips;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BringBloodToHeadGoalTest {

  @ParameterizedTest(name = "{0} rig")
  @CsvSource({"vampire", "vampire_lord"})
  @DisplayName(
      "the clips for handing blood over and taking it ship on every rig that can play them")
  void clipsShip(final String rig) {
    assertTrue(ShippedClips.of(rig).contains(BringBloodToHeadGoal.HAND_OVER_CLIP));
    assertTrue(ShippedClips.of(rig).contains(BringBloodToHeadGoal.TAKE_CLIP));
  }
}
