package com.grahambartley.nightborn.faction;

import com.grahambartley.nightborn.downed.DownedTargeting;
import com.grahambartley.nightborn.servant.Servant;
import com.grahambartley.nightborn.servant.job.DayWorker;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.jetbrains.annotations.Nullable;

public final class Feud {

  public enum Side {
    VAMPIRES,
    HUNTERS,
    NONE
  }

  private Feud() {}

  public static Side side(final boolean vampire, final boolean player, final boolean guildMob) {
    if (vampire) {
      return Side.VAMPIRES;
    }
    return player || guildMob ? Side.HUNTERS : Side.NONE;
  }

  public static Side side(@Nullable final Entity entity) {
    if (!(entity instanceof LivingEntity living)) {
      return Side.NONE;
    }
    return side(
        Vampires.isVampire(living),
        living instanceof PlayerEntity,
        living.getType().isIn(DownedTargeting.HUNTERS));
  }

  public static Side sideOrOwner(@Nullable final Entity entity) {
    final Side own = side(entity);
    return own == Side.NONE ? side(owner(entity)) : own;
  }

  @Nullable
  static Entity owner(@Nullable final Entity entity) {
    final Optional<UUID> owner =
        entity instanceof Servant servant
            ? servant.owner()
            : entity instanceof DayWorker worker ? worker.owner() : Optional.empty();
    return owner.isPresent() && entity.getWorld() instanceof ServerWorld world
        ? world.getEntity(owner.get())
        : null;
  }
}
