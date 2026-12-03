package com.grahambartley.nightborn.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BatFormPoseTest {

  @ParameterizedTest(name = "hanging {0}, on ground {1}, swing {2}, sprinting {3} -> {4}")
  @CsvSource({
    "true, false, 0.0, false, HANG",
    "true, true, 1.0, true, HANG",
    "false, true, 0.0, false, REST",
    "false, true, 0.05, false, REST",
    "false, true, 0.05, true, REST",
    "false, true, 0.06, false, WALK",
    "false, true, 0.16, false, WALK",
    "false, true, 0.06, true, RUN",
    "false, true, 1.0, true, RUN",
    "false, false, 0.0, false, FLY",
    "false, false, 1.0, false, FLY",
    "false, false, 1.0, true, SWOOP"
  })
  @DisplayName("a bat hangs, rests, walks or runs on the ground, flies, and swoops at a sprint")
  void of(
      final boolean hanging,
      final boolean onGround,
      final float swing,
      final boolean sprinting,
      final BatFormPose expected) {
    assertEquals(expected, BatFormPose.of(hanging, onGround, swing, sprinting));
  }

  @ParameterizedTest(name = "{0} -> {1}")
  @CsvSource({"HANG, 1.0", "REST, 1.0", "WALK, 1.0", "RUN, 1.75", "FLY, 1.0", "SWOOP, 1.0"})
  @DisplayName("a run plays the walk faster, in step with how much faster the bat moves")
  void clipSpeed(final BatFormPose pose, final double expected) {
    assertEquals(expected, pose.clipSpeed(), 1.0E-9);
  }
}
