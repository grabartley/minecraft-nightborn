package com.grahambartley.nightborn.weakened;

import com.grahambartley.nightborn.blood.Starvation;
import com.grahambartley.nightborn.server.ServerConfigService;
import net.minecraft.entity.LivingEntity;

public final class WeakenedPowers {

  private WeakenedPowers() {}

  public static boolean stopped(
      final WeakenedSources sources, final boolean downed, final int stopAt) {
    return downed || sources.level(false) >= stopAt || sources.strength(Starvation.SOURCE) > 0;
  }

  public static boolean stopped(final LivingEntity vampire, final boolean atCap) {
    return stopped(
        Weakened.sources(vampire), atCap, ServerConfigService.current().weakened().powersStopAt());
  }
}
