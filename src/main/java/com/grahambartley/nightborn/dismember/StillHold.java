package com.grahambartley.nightborn.dismember;

import net.minecraft.util.math.Vec3d;

public final class StillHold {

  public static final double REACH = 0.5;

  private final Vec3d from;
  private int hurtTime;

  public StillHold(final Vec3d from, final int hurtTime) {
    this.from = from;
    this.hurtTime = hurtTime;
  }

  public boolean breaksOn(final Vec3d at, final int hurtNow) {
    final boolean struck = hurtNow > hurtTime;
    hurtTime = hurtNow;
    return struck || from.squaredDistanceTo(at) > REACH * REACH;
  }
}
