package com.grahambartley.nightborn.mob;

import com.grahambartley.nightborn.dismember.BodyState;
import com.grahambartley.nightborn.dismember.HeadlessRules;
import java.util.Optional;
import net.minecraft.entity.EntityPose;
import software.bernie.geckolib.animation.RawAnimation;

public enum HeadlessClip {
  IDLE("headless_idle", true),
  WALK("headless_walk", true),
  REACH("headless_reach", false),
  HURT("headless_hurt", false);

  public record Cue(
      boolean headless, boolean upright, float limbSwing, boolean swinging, boolean hurt) {

    public static Cue of(
        final BodyState body,
        final boolean alive,
        final EntityPose pose,
        final boolean riding,
        final float limbSwing,
        final boolean swinging,
        final int hurtTime) {
      return new Cue(
          alive && HeadlessRules.headless(body),
          pose == EntityPose.STANDING && !riding,
          limbSwing,
          swinging,
          hurtTime > 0);
    }
  }

  private final String animation;
  private final RawAnimation clip;

  HeadlessClip(final String animation, final boolean loops) {
    this.animation = animation;
    this.clip =
        loops ? RawAnimation.begin().thenLoop(animation) : RawAnimation.begin().thenPlay(animation);
  }

  public static Optional<HeadlessClip> of(final Cue cue) {
    if (!cue.headless() || !cue.upright()) {
      return Optional.empty();
    }
    if (cue.hurt()) {
      return Optional.of(HURT);
    }
    if (cue.swinging()) {
      return Optional.of(REACH);
    }
    return Optional.of(Gait.of(cue.limbSwing()) == Gait.STILL ? IDLE : WALK);
  }

  public String animation() {
    return animation;
  }

  public RawAnimation clip() {
    return clip;
  }
}
