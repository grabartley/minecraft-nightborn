package com.grahambartley.nightborn.gun;

import software.bernie.geckolib.animation.RawAnimation;

public final class PistolClips {

  static final String SPANNED_CLIP = "spanned";
  static final String REST_CLIP = "rest";
  static final String FIRE_CLIP = "fire";

  public static final RawAnimation SPANNED = RawAnimation.begin().thenLoop(SPANNED_CLIP);
  public static final RawAnimation REST = RawAnimation.begin().thenLoop(REST_CLIP);
  public static final RawAnimation FIRE_TO_REST =
      RawAnimation.begin().thenPlay(FIRE_CLIP).thenLoop(REST_CLIP);
  public static final RawAnimation FIRE_TO_SPANNED =
      RawAnimation.begin().thenPlay(FIRE_CLIP).thenLoop(SPANNED_CLIP);

  private PistolClips() {}

  public static RawAnimation next(
      final RawAnimation current, final boolean loaded, final boolean sparked) {
    if (sparked) {
      return loaded ? FIRE_TO_SPANNED : FIRE_TO_REST;
    }
    if (current == FIRE_TO_REST && !loaded || current == FIRE_TO_SPANNED && loaded) {
      return current;
    }
    return loaded ? SPANNED : REST;
  }

  public static boolean sparked(final int seen, final int sparks) {
    return seen >= 0 && seen != sparks;
  }
}
