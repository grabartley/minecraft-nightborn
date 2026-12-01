package com.grahambartley.nightborn.moment;

import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.List;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.StopSoundS2CPacket;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;

final class MomentStage {

  private MomentStage() {}

  static List<ServerPlayerEntity> audience(final ServerPlayerEntity subject, final Moment moment) {
    final int range = ServerConfigService.current().factions().ceremonyRange();
    return subject.getServerWorld().getPlayers().stream()
        .filter(
            viewer ->
                viewer == subject
                    || moment.seenBy(
                        Vampires.isVampire(viewer), viewer.squaredDistanceTo(subject), range))
        .toList();
  }

  static void sound(
      final ServerPlayerEntity subject, final Moment moment, final MomentBeat.Sound sound) {
    final RegistryEntry<SoundEvent> event = RegistryEntry.of(SoundEvent.of(sound.sound()));
    for (final ServerPlayerEntity viewer : audience(subject, moment)) {
      viewer.networkHandler.sendPacket(
          new PlaySoundS2CPacket(
              event,
              sound.category(),
              subject.getX(),
              subject.getY(),
              subject.getZ(),
              sound.volume(),
              sound.pitch(),
              subject.getRandom().nextLong()));
    }
  }

  static void hush(
      final ServerPlayerEntity subject, final Moment moment, final MomentBeat.Sound sound) {
    for (final ServerPlayerEntity viewer : audience(subject, moment)) {
      viewer.networkHandler.sendPacket(new StopSoundS2CPacket(sound.sound(), sound.category()));
    }
  }

  static void burst(
      final ServerPlayerEntity subject, final Moment moment, final MomentBeat.Burst burst) {
    if (!(Registries.PARTICLE_TYPE.get(burst.particle()) instanceof ParticleEffect particle)) {
      return;
    }
    for (final ServerPlayerEntity viewer : audience(subject, moment)) {
      subject
          .getServerWorld()
          .spawnParticles(
              viewer,
              particle,
              false,
              subject.getX(),
              subject.getBodyY(burst.height()),
              subject.getZ(),
              burst.count(),
              burst.spread(),
              burst.spread(),
              burst.spread(),
              burst.speed());
    }
  }
}
