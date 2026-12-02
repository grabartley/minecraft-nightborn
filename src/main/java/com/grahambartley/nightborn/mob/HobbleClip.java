package com.grahambartley.nightborn.mob;

import java.util.Optional;
import software.bernie.geckolib.animation.RawAnimation;

public enum HobbleClip {
  IDLE_LEFT_LEG("hobble_idle_left_leg", true),
  WALK_LEFT_LEG("hobble_walk_left_leg", true),
  HURT_LEFT_LEG("hobble_hurt_left_leg", false),
  IDLE_RIGHT_LEG("hobble_idle_right_leg", true),
  WALK_RIGHT_LEG("hobble_walk_right_leg", true),
  HURT_RIGHT_LEG("hobble_hurt_right_leg", false);

  public record Cue(
      boolean oneLeg, boolean leftLeg, boolean upright, float limbSwing, boolean hurt) {}

  private final String animation;
  private final RawAnimation clip;

  HobbleClip(final String animation, final boolean loops) {
    this.animation = animation;
    this.clip =
        loops ? RawAnimation.begin().thenLoop(animation) : RawAnimation.begin().thenPlay(animation);
  }

  public static Optional<HobbleClip> of(final Cue cue) {
    if (!cue.oneLeg() || !cue.upright()) {
      return Optional.empty();
    }
    if (cue.hurt()) {
      return Optional.of(cue.leftLeg() ? HURT_LEFT_LEG : HURT_RIGHT_LEG);
    }
    if (Gait.of(cue.limbSwing()) != Gait.STILL) {
      return Optional.of(cue.leftLeg() ? WALK_LEFT_LEG : WALK_RIGHT_LEG);
    }
    return Optional.of(cue.leftLeg() ? IDLE_LEFT_LEG : IDLE_RIGHT_LEG);
  }

  public String animation() {
    return animation;
  }

  public RawAnimation clip() {
    return clip;
  }
}
