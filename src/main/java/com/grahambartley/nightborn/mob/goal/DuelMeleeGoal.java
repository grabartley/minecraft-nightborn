package com.grahambartley.nightborn.mob.goal;

import com.grahambartley.nightborn.mob.combat.DuelMelee;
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
    return DuelMelee.startsAtOnce(
            target != null && target.isAlive(), target != null && mob.isInAttackRange(target))
        || super.canStart();
  }
}
