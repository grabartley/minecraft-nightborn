package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.balance.mixin.ProjectileOwnerAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.server.world.ServerWorld;
import org.jetbrains.annotations.Nullable;

final class ShotSweep {

  record Strays(int count, List<String> examples) {}

  private ShotSweep() {}

  static void sweep(final Iterable<Entity> entities, final Set<UUID> roundFighters) {
    final List<Entity> fired = new ArrayList<>();
    for (final Entity entity : entities) {
      if (entity instanceof ProjectileEntity shot
          && StrayShots.fromRound(owner(shot), roundFighters)) {
        fired.add(entity);
      }
    }
    fired.forEach(Entity::discard);
  }

  static Strays outliving(
      final ServerWorld world,
      final Iterable<Entity> entities,
      final Set<UUID> stillFighting,
      final int examples) {
    int count = 0;
    final List<String> named = new ArrayList<>();
    for (final Entity entity : entities) {
      if (entity instanceof ProjectileEntity shot) {
        final UUID owner = owner(shot);
        if (!StrayShots.fromRound(owner, stillFighting)) {
          count++;
          if (named.size() < examples) {
            named.add(describe(world, shot, owner));
          }
        }
      }
    }
    return new Strays(count, named);
  }

  private static String describe(
      final ServerWorld world, final ProjectileEntity shot, @Nullable final UUID ownerId) {
    final Entity owner = ownerId == null ? null : world.getEntity(ownerId);
    return String.format(
        Locale.ROOT,
        "%s at %s fired by %s",
        EntityType.getId(shot.getType()),
        shot.getBlockPos().toShortString(),
        owner == null
            ? "no one left in the world"
            : String.format(
                Locale.ROOT,
                "a %s %s at %s",
                owner.isAlive() ? "living" : "dead",
                EntityType.getId(owner.getType()),
                owner.getBlockPos().toShortString()));
  }

  @Nullable
  private static UUID owner(final ProjectileEntity shot) {
    return ((ProjectileOwnerAccessor) shot).nightborn$ownerUuid();
  }
}
