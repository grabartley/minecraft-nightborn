package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.boss.BossTargets;
import com.grahambartley.nightborn.faction.Hunters;
import com.grahambartley.nightborn.mob.VampireBatEntity;
import com.grahambartley.nightborn.mob.combat.FightBack;
import com.grahambartley.nightborn.vampire.Vampires;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;

public final class GuildFoes {

  private GuildFoes() {}

  public static boolean hunts(final LivingEntity target) {
    return BossTargets.keeperFoe(target, GuildFoes::hunts)
        || HunterTargets.hunts(
            Vampires.isVampire(target),
            target instanceof VampireBatEntity bat && bat.raidsCamp(),
            target instanceof PlayerEntity player && player.isCreative());
  }

  public static <T extends MobEntity & GuildFighter> boolean fights(
      final T fighter, final LivingEntity target) {
    return fighter.foeOf(target)
        || BossTargets.keeperFoe(target, boss -> fights(fighter, boss))
        || threatens(target)
        || FightBack.guildAnswers(
            target == fighter.getAttacker() || target == fighter.getTarget(), member(target));
  }

  public static boolean threatens(final LivingEntity target) {
    return target instanceof MobEntity mob
        && GuildDefenceGoal.defends(
            mob instanceof Monster,
            mob.getType().isIn(GuildDefenceGoal.LEFT_ALONE),
            member(mob.getTarget()),
            mob instanceof GuildFighter);
  }

  private static boolean member(final LivingEntity entity) {
    return member(entity instanceof GuildFighter, Hunters.isHunter(entity));
  }

  static boolean member(final boolean guildFighter, final boolean swornHunter) {
    return guildFighter || swornHunter;
  }
}
