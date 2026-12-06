package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.Nightborn;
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

  public <T extends PathAwareEntity & GuildFighter> GuildDefenceGoal(final T fighter) {
    super(fighter, MobEntity.class, true);
    this.fighter = fighter;
  }

  public static boolean keeps(
      final int ticksSinceThreat,
      final int memoryTicks,
      final boolean inFollowRange,
      final boolean nearHome) {
    return inFollowRange && nearHome && ticksSinceThreat <= memoryTicks;
  }

  @Override
  protected void findClosestTarget() {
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
                        GuildThreats.of(fighter, candidate),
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
    final double reach = getFollowRange();
    return keeps(
        fighter.age - lastThreatAge,
        GuildThreats.defence(fighter).threatMemoryTicks(),
        fighter.squaredDistanceTo(target) <= reach * reach,
        fighter.isInWalkTargetRange(target.getBlockPos()));
  }

  private record Sighted(MobEntity mob, GuildThreat.Kind kind, double distance) {}
}
