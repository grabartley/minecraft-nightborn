package com.grahambartley.nightborn.mob.court;

import net.minecraft.util.math.Vec3d;

public final class Guarding {

  private Guarding() {}

  public static boolean guards(final double leaderToStrangerSquared, final double noticeRange) {
    return leaderToStrangerSquared <= noticeRange * noticeRange;
  }

  static final int FLANKS = 3;
  static final double FLANK_DEGREES = 40.0;

  public static int flank(final int seed) {
    return Math.floorMod(seed, FLANKS) - FLANKS / 2;
  }

  public static Vec3d spot(
      final Vec3d leader, final Vec3d stranger, final double reach, final int flank) {
    final Vec3d toward = new Vec3d(stranger.x - leader.x, 0.0, stranger.z - leader.z);
    if (toward.lengthSquared() < 1.0E-6) {
      return leader;
    }
    return leader.add(
        toward.normalize().rotateY((float) Math.toRadians(flank * FLANK_DEGREES)).multiply(reach));
  }
}
