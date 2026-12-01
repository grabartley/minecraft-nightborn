package com.grahambartley.nightborn.mob.combat;

import com.grahambartley.nightborn.dismember.BodyState;
import net.minecraft.util.math.Vec3d;

public final class MaimedFlight {

  private MaimedFlight() {}

  public static boolean judges(final long lastCutAt, final long judgedCut) {
    return lastCutAt != BodyState.NEVER && lastCutAt != judgedCut;
  }

  public static boolean flees(final boolean stands, final int chance, final double roll) {
    return !stands && roll * 100.0 < chance;
  }

  public static boolean threatNear(
      final boolean threatAlive, final double distance, final int wellAway) {
    return threatAlive && distance < wellAway;
  }

  public static boolean ends(final boolean bleeding, final boolean threatNear) {
    return !bleeding && !threatNear;
  }

  public static boolean headsHome(final Vec3d self, final Vec3d threat, final Vec3d home) {
    return threat.squaredDistanceTo(home) >= self.squaredDistanceTo(home);
  }
}
