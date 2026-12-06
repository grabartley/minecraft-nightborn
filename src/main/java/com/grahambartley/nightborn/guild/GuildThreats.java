package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.guild.build.HunterBuilds;
import com.grahambartley.nightborn.guild.build.HunterDefence;
import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Tameable;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;

public final class GuildThreats {

  private GuildThreats() {}

  public static GuildThreat.Kind of(final MobEntity fighter, final LivingEntity target) {
    final HunterDefence defence = defence(fighter);
    return read(fighter, target).kind(defence.threatMemoryTicks(), defence.threatNearPlayer());
  }

  public static HunterDefence defence(final MobEntity fighter) {
    return HunterBuilds.build(fighter.getRegistryManager()).defence();
  }

  private static GuildThreat read(final MobEntity fighter, final LivingEntity target) {
    final double reach = fighter.getAttributeValue(EntityAttributes.GENERIC_FOLLOW_RANGE);
    final List<LivingEntity> allies =
        fighter
            .getWorld()
            .getEntitiesByClass(
                LivingEntity.class, fighter.getBoundingBox().expand(reach), GuildFoes::member);
    return new GuildThreat(
        target instanceof PlayerEntity,
        target instanceof GuildFighter,
        target.getType().isIn(GuildDefenceGoal.LEFT_ALONE),
        target instanceof Tameable tame && GuildFoes.member(tame.getOwner()),
        target instanceof MobEntity mob && GuildFoes.member(mob.getTarget()),
        ticksSinceHurtAlly(target, allies),
        target instanceof Monster,
        swornPlayerDistance(fighter, target, allies));
  }

  private static int ticksSinceHurtAlly(
      final LivingEntity target, final List<LivingEntity> allies) {
    int since =
        GuildFoes.member(target.getAttacking())
            ? target.age - target.getLastAttackTime()
            : GuildThreat.NEVER;
    for (final LivingEntity ally : allies) {
      if (ally.getAttacker() == target) {
        since = Math.min(since, ally.age - ally.getLastAttackedTime());
      }
    }
    return since;
  }

  private static double swornPlayerDistance(
      final MobEntity fighter, final LivingEntity target, final List<LivingEntity> allies) {
    double nearest = GuildThreat.NO_PLAYER;
    for (final LivingEntity ally : allies) {
      if (ally instanceof PlayerEntity player && !player.isSpectator() && fighter.canSee(player)) {
        nearest = Math.min(nearest, target.distanceTo(player));
      }
    }
    return nearest;
  }
}
