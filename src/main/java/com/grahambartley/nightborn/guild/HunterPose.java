package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.mob.Gait;
import com.grahambartley.nightborn.mob.HobbleClip;
import java.util.Optional;
import software.bernie.geckolib.animation.RawAnimation;

public enum HunterPose {
  IDLE("idle", true, true),
  IDLE_CALM("idle_calm", true, true),
  WALK_CALM("walk_calm", true, true),
  WALK("walk", true, true),
  RUN("run", true, true),
  STAKE_STRIKE("stake_strike", false, false),
  STAKE_STRIKE_LEFT("stake_strike_left", false, false),
  TRADE("trade", true, false);

  public static final int STRIKE_TICKS = 10;

  private final String animation;
  private final RawAnimation clip;
  private final boolean onFoot;

  HunterPose(final String animation, final boolean loops, final boolean onFoot) {
    this.animation = animation;
    this.onFoot = onFoot;
    this.clip =
        loops ? RawAnimation.begin().thenLoop(animation) : RawAnimation.begin().thenPlay(animation);
  }

  public String animation() {
    return animation;
  }

  public RawAnimation clip() {
    return clip;
  }

  public RawAnimation clip(final Optional<HobbleClip> hobble) {
    return onFoot && hobble.isPresent() ? hobble.get().clip() : clip;
  }

  public static HunterPose of(
      final boolean swinging,
      final boolean trading,
      final boolean sprinting,
      final float limbSwing,
      final boolean armed,
      final boolean leftHanded) {
    if (swinging) {
      return leftHanded ? STAKE_STRIKE_LEFT : STAKE_STRIKE;
    }
    if (trading) {
      return TRADE;
    }
    if (Gait.of(limbSwing) == Gait.STILL) {
      return armed ? IDLE : IDLE_CALM;
    }
    if (sprinting) {
      return RUN;
    }
    return armed ? WALK : WALK_CALM;
  }
}
