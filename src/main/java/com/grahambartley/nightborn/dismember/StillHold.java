package com.grahambartley.nightborn.dismember;

import net.minecraft.util.math.Vec3d;

public final class StillHold {

  public static final double REACH = 0.5;

  private StillHold() {}

  public static boolean broken(final Vec3d from, final Vec3d at, final boolean hurt) {
    return hurt || from.squaredDistanceTo(at) > REACH * REACH;
  }
}
