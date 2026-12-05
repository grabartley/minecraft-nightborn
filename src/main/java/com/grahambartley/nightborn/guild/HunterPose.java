package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.mob.Gait;
import com.grahambartley.nightborn.mob.HobbleClip;
import java.util.Optional;
import software.bernie.geckolib.animation.RawAnimation;

public enum HunterPose {
  IDLE("idle", Play.LOOP, true),
  IDLE_CALM("idle_calm", Play.LOOP, true),
  WALK_CALM("walk_calm", Play.LOOP, true),
  WALK("walk", Play.LOOP, true),
  RUN("run", Play.LOOP, true),
  STAKE_STRIKE("stake_strike", Play.ONCE, false),
  STAKE_STRIKE_LEFT("stake_strike_left", Play.ONCE, false),
  KNIFE_STRIKE("knife_strike", Play.ONCE, false),
  KNIFE_STRIKE_LEFT("knife_strike_left", Play.ONCE, false),
  TRADE("trade", Play.LOOP, false),
  BEHEADED_FALL("beheaded_fall", Play.HOLD, false);

  public static final int STRIKE_TICKS = 10;

  private enum Play {
    LOOP,
    ONCE,
    HOLD
  }

  private final String animation;
  private final RawAnimation clip;
  private final boolean onFoot;

  HunterPose(final String animation, final Play play, final boolean onFoot) {
    this.animation = animation;
    this.onFoot = onFoot;
    this.clip =
        switch (play) {
          case LOOP -> RawAnimation.begin().thenLoop(animation);
          case ONCE -> RawAnimation.begin().thenPlay(animation);
          case HOLD -> RawAnimation.begin().thenPlayAndHold(animation);
        };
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
      final boolean beheaded,
      final boolean swinging,
      final boolean trading,
      final boolean sprinting,
      final float limbSwing,
      final boolean armed,
      final boolean leftHanded,
      final boolean slashes) {
    if (beheaded) {
      return BEHEADED_FALL;
    }
    if (swinging && slashes) {
      return leftHanded ? KNIFE_STRIKE_LEFT : KNIFE_STRIKE;
    }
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
