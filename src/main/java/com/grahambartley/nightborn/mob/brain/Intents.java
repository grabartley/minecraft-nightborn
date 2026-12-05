package com.grahambartley.nightborn.mob.brain;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.mob.MobEntity;

public final class Intents {

  static final List<Intent> FIRST = List.of(Intent.RETREAT, Intent.RECOVER, Intent.FINISH);

  private Intents() {}

  public static Intent read(final MobEntity mob) {
    final List<Intent> reported = new ArrayList<>(2);
    for (final PrioritizedGoal goal : mob.goalSelector.getGoals()) {
      if (goal.isRunning() && goal.getGoal() instanceof IntentGoal intentGoal) {
        reported.add(intentGoal.intent());
      }
    }
    return pick(reported, mob.getTarget() != null);
  }

  public static Intent pick(final List<Intent> reported, final boolean hasTarget) {
    for (final Intent first : FIRST) {
      if (reported.contains(first)) {
        return first;
      }
    }
    if (hasTarget) {
      return reported.contains(Intent.CLOSE_IN) ? Intent.CLOSE_IN : Intent.FIGHT;
    }
    return reported.stream().filter(intent -> !intent.fights()).findFirst().orElse(Intent.REST);
  }
}
