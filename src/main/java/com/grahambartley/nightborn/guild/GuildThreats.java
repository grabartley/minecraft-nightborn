package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.guild.build.HunterBuilds;
import com.grahambartley.nightborn.guild.build.HunterDefence;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Tameable;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public final class GuildThreats {

  public static final TagKey<EntityType<?>> LEFT_ALONE =
      TagKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(Nightborn.MOD_ID, "guild_leaves_alone"));

  private GuildThreats() {}

  public static boolean spared(final LivingEntity target) {
    return early(target, false).filter(kind -> !kind.any()).isPresent();
  }

  private static Optional<GuildThreat.Kind> early(
      final LivingEntity target, final boolean targetsAlly) {
    return GuildThreat.early(
        target instanceof PlayerEntity,
        target instanceof GuildFighter,
        target.getType().isIn(LEFT_ALONE),
        target instanceof Tameable tame && GuildFoes.member(tame.getOwner()),
        targetsAlly);
  }

  public static GuildThreat.Kind of(final MobEntity fighter, final LivingEntity target) {
    return of(fighter, target, () -> allies(fighter));
  }

  public static GuildThreat.Kind of(
      final MobEntity fighter,
      final LivingEntity target,
      final Supplier<List<LivingEntity>> nearbyAllies) {
    final Optional<GuildThreat.Kind> early =
        early(target, target instanceof MobEntity mob && GuildFoes.member(mob.getTarget()));
    if (early.isPresent()) {
      return early.get();
    }
    final List<LivingEntity> allies = nearbyAllies.get();
    final HunterDefence defence = defence(fighter);
    final boolean hostile =
        GuildThreat.hostile(
            target instanceof Monster,
            target instanceof Angerable,
            target instanceof Angerable angerable
                && (angerable.hasAngerTime() || angerable.getTarget() != null));
    return new GuildThreat(
            false,
            false,
            false,
            false,
            false,
            GuildThreat.ticksSinceHurt(
                GuildFoes.member(target.getAttacking())
                    ? target.age - target.getLastAttackTime()
                    : GuildThreat.NEVER,
                allies.stream()
                    .filter(ally -> ally.getAttacker() == target)
                    .map(ally -> ally.age - ally.getLastAttackedTime())
                    .toList()),
            hostile,
            hostile
                ? GuildThreat.nearestSwornPlayer(
                    allies.stream()
                        .filter(PlayerEntity.class::isInstance)
                        .map(
                            player ->
                                new GuildThreat.Witness(
                                    target.distanceTo(player),
                                    player.isSpectator(),
                                    fighter.canSee(player)))
                        .toList())
                : GuildThreat.NO_PLAYER)
        .kind(defence.threatMemoryTicks(), defence.threatNearPlayer());
  }

  public static List<LivingEntity> allies(final MobEntity fighter) {
    final double reach = fighter.getAttributeValue(EntityAttributes.GENERIC_FOLLOW_RANGE);
    return fighter
        .getWorld()
        .getEntitiesByClass(
            LivingEntity.class, fighter.getBoundingBox().expand(reach), GuildFoes::member);
  }

  public static HunterDefence defence(final MobEntity fighter) {
    return HunterBuilds.build(fighter.getRegistryManager()).defence();
  }
}
