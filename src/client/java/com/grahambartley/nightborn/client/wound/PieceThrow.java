package com.grahambartley.nightborn.client.wound;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class PieceThrow {

  static final double SPEED = 0.18;
  static final double LIFT = 0.14;
  static final float PLAYER_HEIGHT = 1.8F;
  static final float PLAYER_DRAW_SCALE = 0.9375F;

  private PieceThrow() {}

  public static boolean thrown(
      final boolean lookShown,
      final boolean invisible,
      final boolean bodyHidden,
      final boolean otherForm) {
    return lookShown && !invisible && !bodyHidden && !otherForm;
  }

  public static Vec3d velocity(final float blowYaw, final Vec3d outward, final Vec3d body) {
    final Vec3d flat;
    if (!Float.isNaN(blowYaw)) {
      final float angle = blowYaw * MathHelper.RADIANS_PER_DEGREE;
      flat = new Vec3d(MathHelper.cos(angle), 0.0, MathHelper.sin(angle));
    } else {
      final Vec3d side = new Vec3d(outward.x, 0.0, outward.z);
      flat = side.lengthSquared() < 1.0e-6 ? Vec3d.ZERO : side.normalize();
    }
    return flat.multiply(SPEED).add(0.0, LIFT, 0.0).add(body);
  }

  public static float scale(final float bodyHeight) {
    return bodyHeight / PLAYER_HEIGHT * PLAYER_DRAW_SCALE;
  }
}
