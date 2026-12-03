package com.grahambartley.nightborn.guild;

import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.mob.MobEntity;

public class GuildDefenceGoal extends ActiveTargetGoal<MobEntity> {

  public <T extends MobEntity & GuildFighter> GuildDefenceGoal(final T fighter) {
    super(fighter, MobEntity.class, true, GuildFoes::threatens);
  }

  public static boolean defends(
      final boolean hostile, final boolean attacksMember, final boolean guild) {
    return hostile && attacksMember && !guild;
  }
}
