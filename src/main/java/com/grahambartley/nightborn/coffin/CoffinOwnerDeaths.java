package com.grahambartley.nightborn.coffin;

import com.grahambartley.nightborn.gear.Staking;
import com.grahambartley.nightborn.vampire.NightbornDamage;
import com.grahambartley.nightborn.vampire.Vampires;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.network.ServerPlayerEntity;

public final class CoffinOwnerDeaths {

  private CoffinOwnerDeaths() {}

  public static void register() {
    ServerLivingEntityEvents.AFTER_DEATH.register(CoffinOwnerDeaths::afterDeath);
  }

  private static void afterDeath(final LivingEntity entity, final DamageSource source) {
    if (entity instanceof ServerPlayerEntity player
        && freesCoffin(
            source.isOf(NightbornDamage.SUN) || Staking.staked(source),
            killedByAnotherVampire(player, source))) {
      CoffinOwnership.release(player.server, player.getUuid());
    }
  }

  static boolean freesCoffin(final boolean sunOrStake, final boolean killedByAnotherVampire) {
    return sunOrStake && killedByAnotherVampire;
  }

  private static boolean killedByAnotherVampire(
      final ServerPlayerEntity player, final DamageSource source) {
    final Entity killer =
        source.getAttacker() != null ? source.getAttacker() : player.getPrimeAdversary();
    return killer != null && killer != player && Vampires.isVampire(killer);
  }
}
