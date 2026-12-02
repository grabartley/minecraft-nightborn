package com.grahambartley.nightborn.skill;

import com.grahambartley.nightborn.network.PlayerCues;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ClipShow {

  private ClipShow() {}

  public static void show(final LivingEntity entity, final String clip) {
    if (entity instanceof ServerPlayerEntity player) {
      PlayerCues.power(player, clip);
    } else if (entity instanceof PowerShow show) {
      show.showPower(clip);
    }
  }

  public static void stop(final LivingEntity entity) {
    show(entity, "");
  }
}
