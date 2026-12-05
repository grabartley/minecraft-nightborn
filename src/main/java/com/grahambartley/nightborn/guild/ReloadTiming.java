package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.guild.build.HunterBuilds;
import com.grahambartley.nightborn.hold.Holds;
import net.minecraft.entity.LivingEntity;

public final class ReloadTiming {

  private ReloadTiming() {}

  public static boolean allowed(
      final double distance, final boolean targetHeld, final float beyond) {
    return targetHeld || distance > beyond;
  }

  static boolean pressed(final LivingEntity hunter, final LivingEntity target) {
    return !allowed(
        hunter.distanceTo(target),
        Holds.still(target),
        HunterBuilds.build(hunter.getRegistryManager()).duelling().reloadBeyond());
  }
}
