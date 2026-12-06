package com.grahambartley.nightborn.mob.combat;

import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.brain.GroupViews;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;

public final class SweepBlows {

  private final VampireEntity vampire;
  private final Entity target;
  private final Predicate<Entity> blow;

  public SweepBlows(
      final VampireEntity vampire, final Entity target, final Predicate<Entity> blow) {
    this.vampire = vampire;
    this.target = target;
    this.blow = blow;
  }

  public boolean strike() {
    final boolean landed = blow.test(target);
    final boolean sweeps = vampire.stage().body().sweeps();
    GroupViews.foes(vampire).stream()
        .filter(
            foe ->
                reaches(sweeps, landed, foe == target, foe.isAlive(), vampire.isInAttackRange(foe)))
        .toList()
        .forEach(blow::test);
    return landed;
  }

  public static boolean reaches(
      final boolean sweeps,
      final boolean landed,
      final boolean struckAt,
      final boolean alive,
      final boolean inReach) {
    return sweeps && landed && !struckAt && alive && inReach;
  }
}
