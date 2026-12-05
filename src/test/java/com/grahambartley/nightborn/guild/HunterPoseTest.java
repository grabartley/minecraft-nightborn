package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.dismember.ShippedBodyRules;
import com.grahambartley.nightborn.mob.HobbleClip;
import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class HunterPoseTest {

  @ParameterizedTest(
      name = "swing {0}, trade {1}, sprint {2}, limb swing {3}, armed {4}, left-handed {5}: {6}")
  @CsvSource({
    "true, true, true, 0.5, true, false, STAKE_STRIKE",
    "true, true, true, 0.5, true, true, STAKE_STRIKE_LEFT",
    "true, false, false, 0.0, false, true, STAKE_STRIKE_LEFT",
    "true, false, false, 0.0, false, false, STAKE_STRIKE",
    "false, true, false, 0.5, false, false, TRADE",
    "false, false, false, 0.0, true, false, IDLE",
    "false, false, true, 0.0, true, false, IDLE",
    "false, false, true, 0.05, true, false, IDLE",
    "false, false, false, 0.3, true, false, WALK",
    "false, false, false, 0.3, true, true, WALK",
    "false, false, false, 0.55, true, false, WALK",
    "false, false, true, 0.3, true, false, RUN",
    "false, false, false, 0.8, true, false, WALK",
    "false, false, true, 0.8, true, false, RUN",
    "false, false, false, 0.0, false, false, IDLE_CALM",
    "false, false, true, 0.05, false, false, IDLE_CALM",
    "false, false, false, 0.3, false, false, WALK_CALM",
    "false, false, false, 0.8, false, false, WALK_CALM",
    "false, false, true, 0.3, false, false, RUN"
  })
  void picksTheClipForWhatTheHunterIsDoing(
      final boolean swinging,
      final boolean trading,
      final boolean sprinting,
      final float limbSwing,
      final boolean armed,
      final boolean leftHanded,
      final HunterPose pose) {
    assertEquals(
        pose,
        HunterPose.of(false, swinging, trading, sprinting, limbSwing, armed, leftHanded, false));
  }

  @ParameterizedTest(name = "swing {0}, left-handed {1}, slashes {2}: {3}")
  @CsvSource({
    "true, false, true, KNIFE_STRIKE",
    "true, true, true, KNIFE_STRIKE_LEFT",
    "true, false, false, STAKE_STRIKE",
    "false, false, true, IDLE"
  })
  @DisplayName("a hunter slashes with a knife and thrusts with anything else")
  void slashesWithAKnife(
      final boolean swinging,
      final boolean leftHanded,
      final boolean slashes,
      final HunterPose pose) {
    assertEquals(
        pose, HunterPose.of(false, swinging, false, false, 0.0F, true, leftHanded, slashes));
  }

  @ParameterizedTest(name = "swing {0}, trade {1}, sprint {2}, limb swing {3}")
  @CsvSource({
    "false, false, false, 0.0",
    "true, false, false, 0.0",
    "false, true, false, 0.0",
    "false, false, true, 0.9"
  })
  @DisplayName(
      "a hunter dying with its head off falls in the beheaded clip over anything it was doing")
  void fallsWhenBeheaded(
      final boolean swinging,
      final boolean trading,
      final boolean sprinting,
      final float limbSwing) {
    assertEquals(
        HunterPose.BEHEADED_FALL,
        HunterPose.of(true, swinging, trading, sprinting, limbSwing, true, false, true));
  }

  @ParameterizedTest(name = "{0} with hobble {1}: {2}")
  @CsvSource({
    "IDLE, IDLE_LEFT_LEG, hobble_idle_left_leg",
    "IDLE_CALM, IDLE_RIGHT_LEG, hobble_idle_right_leg",
    "WALK, WALK_LEFT_LEG, hobble_walk_left_leg",
    "WALK_CALM, HURT_RIGHT_LEG, hobble_hurt_right_leg",
    "RUN, WALK_RIGHT_LEG, hobble_walk_right_leg",
    "STAKE_STRIKE, WALK_LEFT_LEG, stake_strike",
    "STAKE_STRIKE_LEFT, IDLE_RIGHT_LEG, stake_strike_left",
    "TRADE, IDLE_LEFT_LEG, trade",
    "IDLE, , idle",
    "WALK_CALM, , walk_calm"
  })
  @DisplayName(
      "a hunter on one leg hobbles in place of standing, walking or running, while a strike or a"
          + " trade still plays its own clip")
  void hobblesOnlyOnFoot(final HunterPose pose, final HobbleClip hobble, final String clip) {
    assertEquals(
        clip, pose.clip(Optional.ofNullable(hobble)).getAnimationStages().get(0).animationName());
  }

  @ParameterizedTest(name = "{0} plays {1}")
  @CsvSource({
    "IDLE, idle",
    "WALK, walk",
    "RUN, run",
    "STAKE_STRIKE, stake_strike",
    "STAKE_STRIKE_LEFT, stake_strike_left",
    "TRADE, trade",
    "IDLE_CALM, idle_calm",
    "WALK_CALM, walk_calm",
    "BEHEADED_FALL, beheaded_fall"
  })
  void playsTheClipOfTheSameName(final HunterPose pose, final String clip) {
    assertEquals(clip, pose.animation());
  }

  static Stream<Arguments> rigPoses() {
    return HunterRigClips.RIGS.stream()
        .flatMap(
            rig ->
                Arrays.stream(HunterPose.values())
                    .filter(pose -> pose != HunterPose.BEHEADED_FALL || maimable(rig))
                    .map(pose -> Arguments.of(rig, pose)));
  }

  private static boolean maimable(final String rig) {
    return ShippedBodyRules.of(rig).maimable();
  }

  @ParameterizedTest(name = "{0} has {1}")
  @MethodSource("rigPoses")
  void everyHunterRigHoldsEveryPose(final String rig, final HunterPose pose) throws IOException {
    assertTrue(HunterRigClips.of(rig).has(pose.animation()));
  }

  @ParameterizedTest(name = "{0} strike clip lasts as long as the strike is held")
  @MethodSource("rigs")
  void holdsTheStrikeForTheLengthOfItsClip(final String rig) throws IOException {
    assertEquals(
        HunterPose.STRIKE_TICKS,
        Math.round(
            HunterRigClips.of(rig)
                    .getAsJsonObject(HunterPose.STAKE_STRIKE.animation())
                    .get("animation_length")
                    .getAsFloat()
                * 20));
  }

  static Stream<String> rigs() {
    return HunterRigClips.RIGS.stream();
  }
}
