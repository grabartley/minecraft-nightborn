package com.grahambartley.nightborn.seeker;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

final class SeekerCasters {

  private SeekerCasters() {}

  static Optional<LivingEntity> find(final MinecraftServer server, final UUID id) {
    final ServerPlayerEntity player = server.getPlayerManager().getPlayer(id);
    if (player != null) {
      return Optional.of(player);
    }
    for (final ServerWorld world : server.getWorlds()) {
      if (world.getEntity(id) instanceof LivingEntity caster && caster.isAlive()) {
        return Optional.of(caster);
      }
    }
    return Optional.empty();
  }
}
