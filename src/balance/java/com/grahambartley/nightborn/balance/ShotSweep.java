package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.balance.mixin.ProjectileOwnerAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.server.world.ServerWorld;
import org.jetbrains.annotations.Nullable;

final class ShotSweep {

  private ShotSweep() {}

  static int sweep(final ServerWorld world, final Set<UUID> roundFighters) {
    final List<Entity> fired = new ArrayList<>();
    for (final Entity entity : world.iterateEntities()) {
      if (entity instanceof ProjectileEntity shot
          && StrayShots.fromRound(owner(shot), roundFighters)) {
        fired.add(entity);
      }
    }
    fired.forEach(Entity::discard);
    return fired.size();
  }

  static int outliving(final ServerWorld world, final Set<UUID> stillFighting) {
    int count = 0;
    for (final Entity entity : world.iterateEntities()) {
      if (entity instanceof ProjectileEntity shot
          && !StrayShots.fromRound(owner(shot), stillFighting)) {
        count++;
      }
    }
    return count;
  }

  @Nullable
  private static UUID owner(final ProjectileEntity shot) {
    return ((ProjectileOwnerAccessor) shot).nightborn$ownerUuid();
  }
}
