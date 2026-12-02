package com.grahambartley.nightborn.mob;

import java.util.Optional;
import software.bernie.geckolib.animation.RawAnimation;

public enum CrawlClip {
  FALL("crawl_fall", false),
  IDLE("crawl_idle", true),
  MOVE("crawl", true),
  MOVE_RIGHT_ARM("crawl_right_arm", true),
  MOVE_LEFT_ARM("crawl_left_arm", true),
  IDLE_RIGHT_ARM("crawl_idle_right_arm", true),
  IDLE_LEFT_ARM("crawl_idle_left_arm", true),
  LIMBLESS("crawl_limbless", true),
  LIMBLESS_IDLE("crawl_limbless_idle", true),
  HURT("crawl_hurt", false),
  STRIKE_RIGHT("crawl_strike_right", false),
  STRIKE_LEFT("crawl_strike_left", false),
  BITE("crawl_bite", true),
  STRIKE_BITE("crawl_bite", false),
  RISE("crawl_rise", false);

  static final float TURN_DEGREES = 2.0F;

  public record Cue(
      boolean crawling,
      boolean falling,
      boolean rising,
      boolean dying,
      boolean hurt,
      boolean striking,
      boolean feeding,
      float limbSwing,
      float turn,
      boolean rightArm,
      boolean leftArm,
      boolean bites) {}

  private final String animation;
  private final RawAnimation clip;

  CrawlClip(final String animation, final boolean loops) {
    this.animation = animation;
    this.clip =
        loops ? RawAnimation.begin().thenLoop(animation) : RawAnimation.begin().thenPlay(animation);
  }

  public static Optional<CrawlClip> of(final Cue cue) {
    if (cue.rising()) {
      return Optional.of(RISE);
    }
    if (cue.dying()) {
      return Optional.of(resting(cue.rightArm(), cue.leftArm()));
    }
    if (!cue.crawling()) {
      return Optional.empty();
    }
    if (cue.falling()) {
      return Optional.of(FALL);
    }
    if (cue.hurt()) {
      return Optional.of(HURT);
    }
    final Optional<CrawlClip> strike =
        cue.striking() ? strike(cue.rightArm(), cue.leftArm(), cue.bites()) : Optional.empty();
    if (strike.isPresent()) {
      return strike;
    }
    if (cue.feeding() && cue.bites()) {
      return Optional.of(BITE);
    }
    return Optional.of(
        moving(cue.limbSwing(), cue.turn())
            ? moving(cue.rightArm(), cue.leftArm())
            : resting(cue.rightArm(), cue.leftArm()));
  }

  public static boolean moving(final float limbSwing, final float turn) {
    return Gait.of(limbSwing) != Gait.STILL || Math.abs(turn) > TURN_DEGREES;
  }

  public boolean strike() {
    return this == STRIKE_RIGHT || this == STRIKE_LEFT || this == STRIKE_BITE;
  }

  public String animation() {
    return animation;
  }

  public RawAnimation clip() {
    return clip;
  }

  private static Optional<CrawlClip> strike(
      final boolean rightArm, final boolean leftArm, final boolean bites) {
    if (rightArm) {
      return Optional.of(STRIKE_RIGHT);
    }
    if (leftArm) {
      return Optional.of(STRIKE_LEFT);
    }
    return bites ? Optional.of(STRIKE_BITE) : Optional.empty();
  }

  private static CrawlClip moving(final boolean rightArm, final boolean leftArm) {
    if (rightArm && leftArm) {
      return MOVE;
    }
    if (rightArm) {
      return MOVE_RIGHT_ARM;
    }
    return leftArm ? MOVE_LEFT_ARM : LIMBLESS;
  }

  private static CrawlClip resting(final boolean rightArm, final boolean leftArm) {
    if (rightArm && leftArm) {
      return IDLE;
    }
    if (rightArm) {
      return IDLE_RIGHT_ARM;
    }
    return leftArm ? IDLE_LEFT_ARM : LIMBLESS_IDLE;
  }
}
