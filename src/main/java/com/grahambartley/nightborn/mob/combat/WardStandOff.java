package com.grahambartley.nightborn.mob.combat;

import net.minecraft.util.math.Vec3d;

public final class WardStandOff {

  private WardStandOff() {}

  public static boolean backsOff(
      final boolean raised, final boolean sees, final double distance, final double reach) {
    return raised && sees && reach > 0.0 && distance < reach;
  }

  public static boolean wards(
      final boolean raised,
      final boolean sees,
      final double distance,
      final double wardRange,
      final int standOff) {
    return backsOff(raised, sees, distance, reach(wardRange, standOff));
  }

  public static double reach(final double wardRange, final int standOff) {
    return standOff > 0 ? wardRange + standOff : 0.0;
  }

  public static Vec3d spot(final Vec3d holder, final Vec3d vampire, final double reach) {
    final Vec3d away = new Vec3d(vampire.x - holder.x, 0.0, vampire.z - holder.z);
    final Vec3d heading =
        away.lengthSquared() < 1.0E-6 ? new Vec3d(1.0, 0.0, 0.0) : away.normalize();
    return new Vec3d(holder.x + heading.x * reach, vampire.y, holder.z + heading.z * reach);
  }
}
