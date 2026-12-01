package com.grahambartley.nightborn.mob.combat;

import com.grahambartley.nightborn.dismember.BodyState;
import net.minecraft.util.math.Vec3d;

public final class MaimedFlight {

  public static final int PLAIN_FLEE_CHANCE = 80;
  public static final long JUDGE_WINDOW_TICKS = 100L;
  public static final int CORNERED_TICKS = 20;

  public enum Course {
    RUN,
    TURN_AT_BAY,
    SAFE
  }

  private MaimedFlight() {}

  public static boolean judges(final long lastCutAt, final long judgedCut, final long now) {
    return lastCutAt != BodyState.NEVER
        && lastCutAt != judgedCut
        && now - lastCutAt <= JUDGE_WINDOW_TICKS;
  }

  public static boolean flees(final boolean stands, final int chance, final double roll) {
    return !stands && roll * 100.0 < chance;
  }

  public static boolean threatNear(
      final boolean threatAlive, final double distance, final int wellAway) {
    return threatAlive && distance < wellAway;
  }

  public static boolean wayOut(final int blockedTicks) {
    return blockedTicks < CORNERED_TICKS;
  }

  public static boolean rests(final boolean fleeing, final boolean wayOut) {
    return !fleeing || !wayOut;
  }

  public static Course course(
      final boolean bleeding, final boolean threatNear, final boolean wayOut) {
    if (!bleeding && !threatNear) {
      return Course.SAFE;
    }
    return wayOut ? Course.RUN : Course.TURN_AT_BAY;
  }

  public static boolean headsHome(final Vec3d self, final Vec3d threat, final Vec3d home) {
    return threat.squaredDistanceTo(home) >= self.squaredDistanceTo(home);
  }
}
