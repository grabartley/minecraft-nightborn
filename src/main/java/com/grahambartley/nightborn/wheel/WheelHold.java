package com.grahambartley.nightborn.wheel;

import java.util.Optional;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class WheelHold {

  public static final long MOST_TICKS = 1200L;

  private WheelHold() {}

  public static boolean holds(final MobEntity mob) {
    final Optional<ServerPlayerEntity> holder = CommandWheel.holder(mob);
    if (holder.isEmpty()) {
      return false;
    }
    final ServerPlayerEntity player = holder.get();
    final long openTicks =
        CommandWheel.menu(player)
            .map(menu -> player.getServerWorld().getTime() - menu.openedAt())
            .orElse(-1L);
    if (!keeps(
        !player.isRemoved(),
        mob.isAlive(),
        mob.getTarget() != null || mob.getAttacker() != null,
        player.canInteractWithEntity(mob, CommandWheel.REACH_SLACK),
        openTicks)) {
      return false;
    }
    mob.getNavigation().stop();
    mob.getMoveControl().moveTo(mob.getX(), mob.getY(), mob.getZ(), 0.0);
    mob.getLookControl().lookAt(player);
    return true;
  }

  public static boolean keeps(
      final boolean holderThere,
      final boolean alive,
      final boolean fighting,
      final boolean inReach,
      final long openTicks) {
    return holderThere && alive && !fighting && inReach && openTicks >= 0 && openTicks < MOST_TICKS;
  }
}
