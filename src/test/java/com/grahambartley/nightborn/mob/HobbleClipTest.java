package com.grahambartley.nightborn.mob;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.BodyState;
import java.util.Optional;
import net.minecraft.entity.EntityPose;
import net.minecraft.util.Arm;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class HobbleClipTest {

  @ParameterizedTest(name = "one leg {0}, left leg {1}, upright {2}, swing {3}, hurt {4}: {5}")
  @CsvSource({
    "false, true, true, 0.0, false, ",
    "false, true, true, 0.9, true, ",
    "true, true, false, 0.0, false, ",
    "true, false, false, 0.9, true, ",
    "true, true, true, 0.0, false, IDLE_LEFT_LEG",
    "true, true, true, 0.05, false, IDLE_LEFT_LEG",
    "true, true, true, 0.3, false, WALK_LEFT_LEG",
    "true, true, true, 0.9, false, WALK_LEFT_LEG",
    "true, true, true, 0.3, true, HURT_LEFT_LEG",
    "true, false, true, 0.0, false, IDLE_RIGHT_LEG",
    "true, false, true, 0.3, false, WALK_RIGHT_LEG",
    "true, false, true, 0.0, true, HURT_RIGHT_LEG"
  })
  @DisplayName(
      "a body on one leg that stands upright hobbles on the leg it has left, flinches when hurt,"
          + " and otherwise hops or stands still")
  void picks(
      final boolean oneLeg,
      final boolean leftLeg,
      final boolean upright,
      final float limbSwing,
      final boolean hurt,
      final HobbleClip expected) {
    assertEquals(
        Optional.ofNullable(expected),
        HobbleClip.of(new HobbleClip.Cue(oneLeg, leftLeg, upright, limbSwing, hurt)));
  }

  @ParameterizedTest(
      name = "lost {0} and {1}, natural {2}, aloft {3}, pose {4}, riding {5}, hurt time {6}: {7}")
  @CsvSource({
    ", , RIGHT, false, STANDING, false, 0, ",
    "RIGHT_LEG, , RIGHT, false, STANDING, false, 0, IDLE_LEFT_LEG",
    "LEFT_LEG, , LEFT, false, STANDING, false, 0, IDLE_RIGHT_LEG",
    "RIGHT_LEG, RIGHT_ARM, RIGHT, false, STANDING, false, 0, IDLE_LEFT_LEG",
    "LEFT_LEG, , RIGHT, false, STANDING, false, 3, HURT_RIGHT_LEG",
    "RIGHT_LEG, LEFT_LEG, RIGHT, false, STANDING, false, 0, ",
    "RIGHT_LEG, , RIGHT, true, STANDING, false, 0, ",
    "RIGHT_LEG, , RIGHT, false, CROUCHING, false, 0, ",
    "RIGHT_LEG, , RIGHT, false, SLEEPING, false, 0, ",
    "RIGHT_LEG, , RIGHT, false, STANDING, true, 0, ",
    "RIGHT_ARM, , RIGHT, false, STANDING, false, 0, "
  })
  @DisplayName(
      "only a body missing exactly one leg, upright on foot and not riding or flying, hobbles,"
          + " and it stands on the leg it still has")
  void readsTheBody(
      final BodyPart first,
      final BodyPart second,
      final Arm natural,
      final boolean aloft,
      final EntityPose pose,
      final boolean riding,
      final int hurtTime,
      final HobbleClip expected) {
    BodyState body = BodyState.WHOLE;
    for (final BodyPart part : new BodyPart[] {first, second}) {
      if (part != null) {
        body = body.cut(part, 0L, 0);
      }
    }
    assertEquals(
        Optional.ofNullable(expected),
        HobbleClip.of(HobbleClip.Cue.of(body, natural, aloft, pose, riding, 0.0F, hurtTime)));
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(HobbleClip.class)
  @DisplayName("every hobble clip ships in each humanoid rig's animation file")
  void shipsForEveryRig(final HobbleClip clip) {
    assertTrue(ShippedClips.of("vampire").contains(clip.animation()));
    assertTrue(ShippedClips.of("vampire_lord").contains(clip.animation()));
    assertTrue(ShippedClips.of("hunter").contains(clip.animation()));
  }
}
