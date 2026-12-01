package com.grahambartley.nightborn.mob.court;

import net.minecraft.util.math.Vec3d;

public final class Guarding {

  private Guarding() {}

  public static boolean guards(final double leaderToStrangerSquared, final double noticeRange) {
    return leaderToStrangerSquared <= noticeRange * noticeRange;
  }

  public static Vec3d spot(final Vec3d leader, final Vec3d stranger, final double reach) {
    final Vec3d toward = new Vec3d(stranger.x - leader.x, 0.0, stranger.z - leader.z);
    if (toward.lengthSquared() < 1.0E-6) {
      return leader;
    }
    return leader.add(toward.normalize().multiply(reach));
  }
}
