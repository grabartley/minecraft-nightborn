package com.grahambartley.nightborn.mob.goal;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.mob.PathAwareEntity;

public class DuelMeleeGoal extends MeleeAttackGoal {

  public DuelMeleeGoal(final PathAwareEntity mob, final double speed) {
    super(mob, speed, true);
  }

  @Override
  public boolean canStart() {
    final LivingEntity target = mob.getTarget();
    return target != null && target.isAlive() && mob.isInAttackRange(target) || super.canStart();
  }
}
