package com.grahambartley.nightborn.mob.combat;

import com.grahambartley.nightborn.mob.stage.StageRecovery;
import java.util.List;

public final class Recovery {

  public static final int TICKS_PER_SECOND = 20;
  public static final int HURT_LATELY_TICKS = TICKS_PER_SECOND;

  private Recovery() {}

  public static boolean starts(
      final StageRecovery recovery,
      final boolean resting,
      final boolean warded,
      final boolean freed,
      final int healthPercent,
      final boolean hurtLately) {
    return recovery.recovers()
        && !resting
        && (warded || freed || healthPercent < recovery.below() && hurtLately);
  }

  public static boolean ends(
      final StageRecovery recovery,
      final float gainedPercent,
      final int ticks,
      final boolean foeNear) {
    return gainedPercent >= recovery.gain()
        || ticks >= recovery.seconds() * TICKS_PER_SECOND
        || !foeNear;
  }

  public static int restTicks(final StageRecovery recovery) {
    return recovery.restSeconds() * TICKS_PER_SECOND;
  }

  public static boolean hurtLately(final int age, final int lastAttacked) {
    return lastAttacked > 0 && age - lastAttacked <= HURT_LATELY_TICKS;
  }

  public static boolean freed(
      final boolean wasHeld, final long heldUntil, final long now, final int window) {
    return wasHeld && heldUntil <= now && now - heldUntil <= window;
  }

  public static float gainedPercent(final float from, final float now, final float maxHealth) {
    return maxHealth <= 0.0F ? 0.0F : 100.0F * (now - from) / maxHealth;
  }

  public static boolean foeNear(final List<Double> foeDistances, final StageRecovery recovery) {
    return foeDistances.stream().anyMatch(distance -> distance <= recovery.clear());
  }

  public static double misfit(final List<Double> foeDistances, final StageRecovery recovery) {
    double misfit = 0.0;
    for (final double distance : foeDistances) {
      misfit +=
          Math.max(0.0, recovery.near() - distance) + Math.max(0.0, distance - recovery.far());
    }
    return misfit;
  }
}
