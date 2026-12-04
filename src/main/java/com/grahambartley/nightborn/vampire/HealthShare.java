package com.grahambartley.nightborn.vampire;

import net.minecraft.entity.LivingEntity;

public final class HealthShare {

  private HealthShare() {}

  public static float kept(final float health, final float oldMax, final float newMax) {
    if (oldMax <= 0.0F || newMax <= 0.0F || oldMax == newMax) {
      return Math.min(health, newMax);
    }
    return Math.min(newMax, health / oldMax * newMax);
  }

  public static void across(final LivingEntity entity, final Runnable change) {
    final float health = entity.getHealth();
    final float before = entity.getMaxHealth();
    change.run();
    final float after = entity.getMaxHealth();
    if (after != before && entity.isAlive()) {
      entity.setHealth(kept(health, before, after));
    }
  }
}
