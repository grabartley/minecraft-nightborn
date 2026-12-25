package com.grahambartley.nightborn.gametest;

import com.grahambartley.shared.guns.api.GunContents;
import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunShooting;
import com.grahambartley.shared.guns.api.GunStat;
import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import org.jetbrains.annotations.Nullable;

final class SteadyGuns {

  @Nullable private static LivingEntity steady;

  static {
    GunEvents.STATS.register(
        (holder, gun, stats) ->
            holder == steady
                ? stats
                    .with(GunStat.CONE, 0.0)
                    .with(GunStat.AIMED_SPREAD, 0.0)
                    .with(GunStat.AIMED_MOVING_SPREAD, 0.0)
                    .with(GunStat.HIP_SPREAD, 0.0)
                    .with(GunStat.MOVING_SPREAD, 0.0)
                : stats);
  }

  private SteadyGuns() {}

  static void fire(
      final TestContext context,
      final ServerPlayerEntity shooter,
      final Item gun,
      final Item round,
      @Nullable final LivingEntity target) {
    final ItemStack loaded = new ItemStack(gun);
    GunContents.loaded(new ItemStack(round), List.of()).putIn(loaded);
    shooter.setStackInHand(Hand.MAIN_HAND, loaded);
    steady = shooter;
    try {
      context.assertEquals(
          GunShooting.Outcome.FIRED,
          GunShooting.fire(context.getWorld(), shooter, Hand.MAIN_HAND, 0.0F, target),
          "a clean loaded gun fires");
    } finally {
      steady = null;
    }
  }
}
