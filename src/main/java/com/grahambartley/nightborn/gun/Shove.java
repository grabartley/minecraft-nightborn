package com.grahambartley.nightborn.gun;

import net.minecraft.util.math.Vec3d;

public final class Shove {

  static final double GROUND_DRAG = 0.546;

  private Shove() {}

  public static double speed(final double blocks) {
    return Math.max(0.0, blocks) * (1.0 - GROUND_DRAG);
  }

  public static Vec3d along(final Vec3d heading, final double blocks) {
    final Vec3d flat = new Vec3d(heading.x, 0.0, heading.z);
    return flat.lengthSquared() < 1.0E-8 ? Vec3d.ZERO : flat.normalize().multiply(speed(blocks));
  }
}
