package com.grahambartley.nightborn.gear;

import com.grahambartley.nightborn.gore.GoreParticles;
import com.grahambartley.nightborn.sound.NightbornSounds;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public final class WindowBlowShow {

  static final int BURST = 12;
  static final double SPREAD = 0.25;
  static final double BURST_SPEED = 0.15;

  private WindowBlowShow() {}

  static void register() {
    ServerLivingEntityEvents.AFTER_DAMAGE.register(
        (entity, source, base, taken, blocked) -> {
          if (shows(blocked, taken, WindowBlows.landedBy(entity, source))) {
            show(entity);
          }
        });
  }

  public static boolean shows(final boolean blocked, final float taken, final boolean window) {
    return !blocked && taken > 0.0F && window;
  }

  private static void show(final LivingEntity target) {
    if (!(target.getWorld() instanceof ServerWorld world)) {
      return;
    }
    world.playSound(
        null,
        target.getBlockPos(),
        NightbornSounds.WINDOW_BLOW,
        target.getSoundCategory(),
        1.0F,
        NightbornSounds.variedPitch(target.getRandom()));
    world.spawnParticles(
        GoreParticles.SPLAT,
        target.getX(),
        target.getBodyY(0.6),
        target.getZ(),
        BURST,
        SPREAD,
        SPREAD,
        SPREAD,
        BURST_SPEED);
  }
}
