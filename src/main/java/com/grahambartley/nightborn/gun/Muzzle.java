package com.grahambartley.nightborn.gun;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class Muzzle {

  static final double REACH = 1.1;
  static final double DROP = 0.35;
  static final double SIDE = 0.35;

  private Muzzle() {}

  public static Vec3d offset(final Vec3d facing, final float yaw, final boolean rightArm) {
    final float radians = yaw * MathHelper.RADIANS_PER_DEGREE;
    final Vec3d right = new Vec3d(-MathHelper.cos(radians), 0.0, -MathHelper.sin(radians));
    return facing.multiply(REACH).add(0.0, -DROP, 0.0).add(right.multiply(rightArm ? SIDE : -SIDE));
  }
}
