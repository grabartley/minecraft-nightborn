package com.grahambartley.nightborn.raid;

import com.grahambartley.nightborn.accessory.GiftAttributes;
import com.grahambartley.nightborn.coffin.CoffinSleepers;
import com.grahambartley.nightborn.config.RaidSettings;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;

public final class HouseNoise {

  static final NoiseLevels LEVELS = new NoiseLevels();

  private HouseNoise() {}

  static boolean heard(
      final boolean spectator, final boolean creative, final boolean alive, final boolean vampire) {
    return !spectator && !creative && alive && !vampire;
  }

  public static void make(final LivingEntity maker, final NoiseAct act) {
    if (!heard(
            maker.isSpectator(),
            maker instanceof PlayerEntity player && player.isCreative(),
            maker.isAlive(),
            Vampires.isVampire(maker))
        || !(maker.getWorld() instanceof ServerWorld world)) {
      return;
    }
    RaidData.noise(world.getRegistryManager(), act)
        .filter(kind -> !kind.silent())
        .ifPresent(kind -> carry(world, maker, kind));
  }

  static void settle(final long now) {
    LEVELS.settle(now, ServerConfigService.current().raids().noiseFade());
  }

  static void forget(final LivingEntity sleeper) {
    LEVELS.forget(sleeper.getUuid());
  }

  static void register() {
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> LEVELS.clear());
  }

  private static void carry(
      final ServerWorld world, final LivingEntity maker, final NoiseKind kind) {
    final RaidSettings settings = ServerConfigService.current().raids();
    final long now = world.getTime();
    for (final LivingEntity sleeper : sleepers(world, maker, kind.reach())) {
      final double level =
          LEVELS.hear(
              sleeper.getUuid(),
              kind.loudness() * GiftAttributes.value(maker, GiftAttributes.HOUSE_NOISE),
              now,
              settings.noiseFade());
      if (Noise.wakes(level, settings.wakeNoise())) {
        HouseAlarm.wake(world, sleeper, maker);
      }
    }
  }

  private static List<LivingEntity> sleepers(
      final ServerWorld world, final LivingEntity maker, final int reach) {
    return world.getEntitiesByClass(
        LivingEntity.class,
        new Box(maker.getBlockPos()).expand(reach),
        sleeper ->
            sleeper != maker
                && sleeper.isAlive()
                && sleeper.isSleeping()
                && Vampires.isVampire(sleeper)
                && CoffinSleepers.inCoffin(sleeper)
                && Noise.carries(sleeper.squaredDistanceTo(maker), reach));
  }
}
