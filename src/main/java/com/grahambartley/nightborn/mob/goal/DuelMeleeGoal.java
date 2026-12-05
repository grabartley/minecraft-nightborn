package com.grahambartley.nightborn.mob.goal;

import com.grahambartley.nightborn.dismember.LimbPenalties;
import com.grahambartley.nightborn.fight.MeleePace;
import com.grahambartley.nightborn.mixin.MeleeAttackGoalAccessor;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.mob.PathAwareEntity;

public class DuelMeleeGoal extends MeleeAttackGoal {

  static final int BASE_TICKS = 20;

  public DuelMeleeGoal(final PathAwareEntity mob, final double speed) {
    super(mob, speed, true);
  }

  @Override
  public boolean canStart() {
    return inReach() || super.canStart();
  }

  @Override
  public void start() {
    final boolean inReach = inReach();
    super.start();
    if (inReach) {
      mob.getNavigation().stop();
    }
    ((MeleeAttackGoalAccessor) this)
        .nightborn$setCooldown(
            MeleePace.remaining(
                LimbPenalties.meleeCooldown(mob, MeleePace.cooldown(mob, BASE_TICKS)),
                mob.age,
                mob.getLastAttackTime()));
  }

  private boolean inReach() {
    final LivingEntity target = mob.getTarget();
    return target != null && target.isAlive() && mob.isInAttackRange(target);
  }
}
