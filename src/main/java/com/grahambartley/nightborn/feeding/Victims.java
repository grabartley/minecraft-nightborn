package com.grahambartley.nightborn.feeding;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;

final class Victims {

  private Victims() {}

  static Optional<LivingEntity> find(final MinecraftServer server, final UUID victim) {
    for (final ServerWorld world : server.getWorlds()) {
      if (world.getEntity(victim) instanceof LivingEntity living) {
        return Optional.of(living);
      }
    }
    return Optional.empty();
  }
}
