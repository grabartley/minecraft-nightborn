package com.grahambartley.nightborn.mob;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.BodyState;
import java.util.Optional;
import net.minecraft.entity.EntityPose;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class HeadlessClipTest {

  @ParameterizedTest(name = "headless {0}, upright {1}, swing {2}, swinging {3}, hurt {4}: {5}")
  @CsvSource({
    "false, true, 0.0, false, false, ",
    "false, true, 0.9, true, true, ",
    "true, false, 0.0, false, false, ",
    "true, false, 0.9, true, true, ",
    "true, true, 0.0, false, false, IDLE",
    "true, true, 0.05, false, false, IDLE",
    "true, true, 0.3, false, false, WALK",
    "true, true, 0.9, false, false, WALK",
    "true, true, 0.0, true, false, REACH",
    "true, true, 0.9, true, false, REACH",
    "true, true, 0.0, false, true, HURT",
    "true, true, 0.9, true, true, HURT"
  })
  @DisplayName(
      "an upright headless body flinches when hurt, reaches when it strikes, and otherwise gropes"
          + " where it stands or as it walks")
  void picks(
      final boolean headless,
      final boolean upright,
      final float limbSwing,
      final boolean swinging,
      final boolean hurt,
      final HeadlessClip expected) {
    assertEquals(
        Optional.ofNullable(expected),
        HeadlessClip.of(new HeadlessClip.Cue(headless, upright, limbSwing, swinging, hurt)));
  }

  @ParameterizedTest(
      name = "lost {0}, alive {1}, pose {2}, riding {3}, swinging {4}, hurt {5}: {6}")
  @CsvSource({
    ", true, STANDING, false, false, 0, ",
    "RIGHT_ARM, true, STANDING, false, false, 0, ",
    "HEAD, true, STANDING, false, false, 0, IDLE",
    "HEAD, true, STANDING, false, true, 0, REACH",
    "HEAD, true, STANDING, false, false, 4, HURT",
    "HEAD, false, STANDING, false, false, 0, ",
    "HEAD, true, CROUCHING, false, false, 0, ",
    "HEAD, true, SWIMMING, false, false, 0, ",
    "HEAD, true, STANDING, true, false, 0, "
  })
  @DisplayName(
      "only a living body with no head, upright on foot and not riding, gropes; a dead one falls in"
          + " its own clip instead")
  void readsTheBody(
      final BodyPart lost,
      final boolean alive,
      final EntityPose pose,
      final boolean riding,
      final boolean swinging,
      final int hurtTime,
      final HeadlessClip expected) {
    final BodyState body = lost == null ? BodyState.WHOLE : BodyState.WHOLE.cut(lost, 0L, 0);
    assertEquals(
        Optional.ofNullable(expected),
        HeadlessClip.of(HeadlessClip.Cue.of(body, alive, pose, riding, 0.0F, swinging, hurtTime)));
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(HeadlessClip.class)
  @DisplayName(
      "every headless clip ships for both vampire rigs, and the player rig reads it from the shared"
          + " vampire clips")
  void shipsForEveryVampireRig(final HeadlessClip clip) {
    assertTrue(ShippedClips.of("vampire").contains(clip.animation()));
    assertTrue(ShippedClips.of("vampire_lord").contains(clip.animation()));
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"vampire", "vampire_lord"})
  @DisplayName("a beheaded vampire has its own fall into the downed pose on every vampire rig")
  void downedHeadlessShips(final String rig) {
    assertTrue(ShippedClips.of(rig).contains(VampirePose.DOWNED_HEADLESS.animation()));
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"vampire", "hunter"})
  @DisplayName(
      "a beheaded human falls in its own clip on the hunter rig and in the shared clips the player rig reads")
  void beheadedFallShips(final String rig) {
    assertTrue(ShippedClips.of(rig).contains(VampirePose.BEHEADED_FALL.animation()));
  }
}
