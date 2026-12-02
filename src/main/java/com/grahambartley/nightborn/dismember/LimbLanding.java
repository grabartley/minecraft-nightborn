package com.grahambartley.nightborn.dismember;

import net.minecraft.util.math.Vec3d;

public record LimbLanding(Vec3d from, long landsAt) {

  public enum Step {
    WAIT,
    LAND,
    CUT_SHORT,
    DROP
  }

  public Step step(final boolean here, final Vec3d at, final boolean hurt, final long now) {
    if (!here) {
      return Step.DROP;
    }
    if (StillHold.broken(from, at, hurt)) {
      return Step.CUT_SHORT;
    }
    return now >= landsAt ? Step.LAND : Step.WAIT;
  }
}
