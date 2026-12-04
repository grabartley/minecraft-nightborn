package com.grahambartley.nightborn.balance;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;

final class ArenaClearance {

  private ArenaClearance() {}

  static int clear(
      final ServerWorld world, final Box ground, final Collection<? extends Entity> fighters) {
    final Set<Entity> leaving =
        new LinkedHashSet<>(
            world.getEntitiesByClass(Entity.class, ground, e -> !(e instanceof PlayerEntity)));
    fighters.stream()
        .filter(fighter -> !(fighter instanceof PlayerEntity) && !fighter.isRemoved())
        .forEach(leaving::add);
    leaving.forEach(Entity::discard);
    return leaving.size();
  }
}
