package com.grahambartley.nightborn.client.anim;

public final class RootLift {

  static final double PIXELS_PER_BLOCK = 16.0;

  private RootLift() {}

  public static float blocks(final double pixels, final float modelScale) {
    return (float) (pixels / PIXELS_PER_BLOCK * modelScale);
  }
}
