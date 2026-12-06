package com.grahambartley.nightborn.guild;

import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;

public class GuildDefenceGoal extends ActiveTargetGoal<MobEntity> {

  private final PathAwareEntity fighter;
  private int lastThreatAge;
  private int lastSeenAge;

  public <T extends PathAwareEntity & GuildFighter> GuildDefenceGoal(final T fighter) {
    super(fighter, MobEntity.class, true);
    this.fighter = fighter;
  }

  public static boolean keeps(
      final int ticksSinceThreat,
      final int memoryTicks,
      final int ticksUnseen,
      final int mostUnseen,
      final boolean withinReach) {
    return withinReach && ticksSinceThreat <= memoryTicks && ticksUnseen <= mostUnseen;
  }

  @Override
  protected void findClosestTarget() {
    final List<LivingEntity> allies = GuildThreats.allies(fighter);
    targetEntity =
        fighter
            .getWorld()
            .getEntitiesByClass(
                MobEntity.class,
                getSearchBox(getFollowRange()),
                candidate -> fighter.isInWalkTargetRange(candidate.getBlockPos()))
            .stream()
            .map(
                candidate ->
                    new Sighted(
                        candidate,
                        GuildThreats.of(fighter, candidate, () -> allies),
                        fighter.squaredDistanceTo(candidate)))
            .filter(sighted -> sighted.kind().any())
            .filter(sighted -> targetPredicate.test(fighter, sighted.mob()))
            .min(
                (first, second) ->
                    GuildThreat.order(
                        first.kind(), first.distance(), second.kind(), second.distance()))
            .map(Sighted::mob)
            .orElse(null);
  }

  @Override
  public void start() {
    super.start();
    lastThreatAge = fighter.age;
    lastSeenAge = fighter.age;
  }

  @Override
  public boolean shouldContinue() {
    final LivingEntity target = fighter.getTarget();
    if (target == null || target != targetEntity || !target.isAlive()) {
      return false;
    }
    if (GuildThreats.of(fighter, target).any()) {
      lastThreatAge = fighter.age;
    }
    if (fighter.getVisibilityCache().canSee(target)) {
      lastSeenAge = fighter.age;
    }
    final double reach = getFollowRange();
    return keeps(
        fighter.age - lastThreatAge,
        GuildThreats.defence(fighter).threatMemoryTicks(),
        fighter.age - lastSeenAge,
        maxTimeWithoutVisibility,
        fighter.squaredDistanceTo(target) <= reach * reach
            && !fighter.isTeammate(target)
            && !GuildThreats.spared(target)
            && fighter.isInWalkTargetRange(target.getBlockPos()));
  }

  private record Sighted(MobEntity mob, GuildThreat.Kind kind, double distance) {}
}
