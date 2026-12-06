package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.Nightborn;
import java.util.List;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public class GuildDefenceGoal extends ActiveTargetGoal<MobEntity> {

  public static final TagKey<EntityType<?>> LEFT_ALONE =
      TagKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(Nightborn.MOD_ID, "guild_leaves_alone"));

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
            .filter(candidate -> targetPredicate.test(fighter, candidate))
            .map(
                candidate ->
                    new Sighted(
                        candidate,
                        GuildThreats.of(fighter, candidate, () -> allies),
                        fighter.squaredDistanceTo(candidate)))
            .filter(sighted -> sighted.kind().any())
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
            && fighter.isInWalkTargetRange(target.getBlockPos()));
  }

  private record Sighted(MobEntity mob, GuildThreat.Kind kind, double distance) {}
}
