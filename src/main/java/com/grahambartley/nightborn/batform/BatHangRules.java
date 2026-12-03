package com.grahambartley.nightborn.batform;

import com.grahambartley.nightborn.core.NightTime;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class BatHangRules {

  static final double HANG_DROP = 1.0;
  static final double SLIP = 0.25;

  private BatHangRules() {}

  public static boolean grips(
      final boolean underside, final boolean hanging, final double headY, final double ceilingY) {
    return underside && !hanging && ceilingY >= headY;
  }

  public static boolean unblocked(
      final boolean pathClear, final BlockPos stoppedAt, final BlockPos anchor) {
    return pathClear || stoppedAt.equals(anchor);
  }

  public static Vec3d spot(final BlockPos anchor) {
    return new Vec3d(anchor.getX() + 0.5, anchor.getY() - HANG_DROP, anchor.getZ() + 0.5);
  }

  public static Vec3d standingFeet(final BlockPos anchor, final double standingHeight) {
    return new Vec3d(anchor.getX() + 0.5, anchor.getY() - standingHeight, anchor.getZ() + 0.5);
  }

  public static boolean slips(final double distanceFromSpot) {
    return distanceFromSpot > SLIP;
  }

  public static boolean armed(
      final boolean hanging, final boolean pressing, final boolean wasArmed) {
    return hanging && (wasArmed || !pressing);
  }

  public static boolean letsGo(final boolean armed, final boolean pressing) {
    return armed && pressing;
  }

  public static boolean hungThroughNight(final long since, final long now) {
    final long firstNight =
        Math.floorDiv(since - NightTime.DUSK + NightTime.DAY_LENGTH - 1, NightTime.DAY_LENGTH);
    return now >= firstNight * NightTime.DAY_LENGTH + NightTime.DAWN;
  }
}
