package com.grahambartley.nightborn.wheel;

import java.util.Optional;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class WheelHold {

  static final long MOST_TICKS = 1200L;

  private WheelHold() {}

  public static boolean holdIfOpen(final MobEntity mob) {
    final Optional<CommandWheel.Holder> holder =
        CommandWheel.holder(mob).filter(open -> keepsFor(mob, open));
    holder.ifPresent(open -> stand(mob, open.player()));
    return holder.isPresent();
  }

  private static boolean keepsFor(final MobEntity mob, final CommandWheel.Holder holder) {
    final ServerPlayerEntity player = holder.player();
    return keeps(
        !player.isRemoved(),
        mob.isAlive(),
        mob.getTarget() != null,
        player.canInteractWithEntity(mob, CommandWheel.REACH_SLACK),
        player.getServerWorld().getTime() - holder.menu().openedAt());
  }

  private static void stand(final MobEntity mob, final ServerPlayerEntity player) {
    mob.getNavigation().stop();
    mob.getMoveControl().moveTo(mob.getX(), mob.getY(), mob.getZ(), 0.0);
    mob.getLookControl().lookAt(player);
  }

  static boolean keeps(
      final boolean holderThere,
      final boolean alive,
      final boolean fighting,
      final boolean inReach,
      final long openTicks) {
    return holderThere && alive && !fighting && inReach && openTicks < MOST_TICKS;
  }
}
