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

  @ParameterizedTest(name = "headless {0}, upright {1}, swing {2}, reaching {3}, hurt {4}: {5}")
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
      "an upright headless body flinches when hurt, reaches while its strike is held, and otherwise"
          + " gropes"
          + " where it stands or as it walks")
  void picks(
      final boolean headless,
      final boolean upright,
      final float limbSwing,
      final boolean reaching,
      final boolean hurt,
      final HeadlessClip expected) {
    final HeadlessClip.Cue cue = new HeadlessClip.Cue(headless, upright, limbSwing, reaching, hurt);
    assertEquals(Optional.ofNullable(expected), HeadlessClip.of(cue));
    assertEquals(expected != null, HeadlessClip.gropes(cue));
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
      final boolean reaching,
      final int hurtTime,
      final HeadlessClip expected) {
    final BodyState body = lost == null ? BodyState.WHOLE : BodyState.WHOLE.cut(lost, 0L, 0);
    assertEquals(
        Optional.ofNullable(expected),
        HeadlessClip.of(HeadlessClip.Cue.of(body, alive, pose, riding, 0.0F, reaching, hurtTime)));
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"vampire", "vampire_lord"})
  @DisplayName("the reach is held for exactly as long as its clip runs on every vampire rig")
  void holdsTheReachForItsClip(final String rig) {
    assertEquals(
        HeadlessClip.REACH_TICKS,
        Math.round(ShippedClips.seconds(rig, HeadlessClip.REACH.animation()) * 20));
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
}
