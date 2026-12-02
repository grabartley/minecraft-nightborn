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

  public static final int REACH_TICKS = 12;

  public record Cue(
      boolean headless, boolean upright, float limbSwing, boolean reaching, boolean hurt) {

    public static Cue of(
        final BodyState body,
        final boolean alive,
        final EntityPose pose,
        final boolean riding,
        final float limbSwing,
        final boolean reaching,
        final int hurtTime) {
      return new Cue(
          alive && HeadlessRules.headless(body),
          pose == EntityPose.STANDING && !riding,
          limbSwing,
          reaching,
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
    if (!gropes(cue)) {
      return Optional.empty();
    }
    if (cue.hurt()) {
      return Optional.of(HURT);
    }
    if (cue.reaching()) {
      return Optional.of(REACH);
    }
    return Optional.of(Gait.of(cue.limbSwing()) == Gait.STILL ? IDLE : WALK);
  }

  public static boolean gropes(final Cue cue) {
    return cue.headless() && cue.upright();
  }

  public String animation() {
    return animation;
  }

  public RawAnimation clip() {
    return clip;
  }
}
