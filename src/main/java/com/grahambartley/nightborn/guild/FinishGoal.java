package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.guild.build.HunterBuilds;
import com.grahambartley.nightborn.mob.brain.GroupViews;
import com.grahambartley.nightborn.mob.brain.Intent;
import com.grahambartley.nightborn.mob.brain.IntentGoal;
import com.grahambartley.nightborn.mob.combat.NearerFoe;
import com.grahambartley.nightborn.skill.Powers;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.jetbrains.annotations.Nullable;

public final class FinishGoal<T extends PathAwareEntity & KitWielder> extends Goal
    implements IntentGoal {

  private final T hunter;
  @Nullable private LivingEntity vampire;
  private long nextCheck;

  public FinishGoal(final T hunter) {
    this.hunter = hunter;
    setControls(EnumSet.noneOf(Control.class));
  }

  @Override
  public boolean canStart() {
    final long now = hunter.getWorld().getTime();
    if (now < nextCheck) {
      return false;
    }
    nextCheck = now + NearerFoe.CHECK_TICKS;
    hunter.finishing().forget(this::stillDown);
    final LivingEntity target = hunter.getTarget();
    vampire = hunter.carriesStake() ? downed().orElse(null) : null;
    if (vampire != null && chosen(vampire)) {
      return true;
    }
    if (target != null && helpless(target) && !hunter.finishing().on(target.getUuid())) {
      hunter.setTarget(null);
    }
    vampire = null;
    return false;
  }

  @Override
  public boolean shouldContinue() {
    return vampire != null
        && helpless(vampire)
        && hunter.carriesStake()
        && !hunter.finishing().givesUp(giveUpHits());
  }

  @Override
  public void start() {
    hunter.finishing().begin(vampire.getUuid(), hunter.getLastAttackedTime());
    hunter.setTarget(vampire);
  }

  @Override
  public void tick() {
    hunter.finishing().tick(hunter.getLastAttackedTime());
    if (vampire != null && hunter.getTarget() != vampire) {
      hunter.setTarget(vampire);
    }
  }

  @Override
  public void stop() {
    final boolean gaveUp = hunter.finishing().givesUp(giveUpHits());
    hunter.finishing().end(giveUpHits());
    if (gaveUp && hunter.getTarget() == vampire) {
      hunter.setTarget(null);
    }
    vampire = null;
  }

  @Override
  public Intent intent() {
    return Intent.FINISH;
  }

  private Optional<LivingEntity> downed() {
    return hunter
        .getWorld()
        .getEntitiesByClass(
            LivingEntity.class,
            hunter.getBoundingBox().expand(followRange()),
            candidate -> helpless(candidate) && !hunter.finishing().declines(candidate.getUuid()))
        .stream()
        .min(Comparator.comparingDouble(hunter::squaredDistanceTo));
  }

  private boolean chosen(final LivingEntity downed) {
    final List<StakeFinisher.Candidate> others =
        hunter
            .getWorld()
            .getEntitiesByClass(
                MobEntity.class,
                downed.getBoundingBox().expand(followRange()),
                other ->
                    other != hunter
                        && other.isAlive()
                        && other instanceof GuildFighter fighter
                        && fighter.carriesStake())
            .stream()
            .map(other -> candidate(other, (GuildFighter) other, downed))
            .toList();
    return StakeFinisher.chosen(candidate(hunter, hunter, downed), others);
  }

  private static StakeFinisher.Candidate candidate(
      final MobEntity fighter, final GuildFighter guild, final LivingEntity downed) {
    return new StakeFinisher.Candidate(
        fighter.getId(),
        fighter.squaredDistanceTo(downed),
        underMeleeAttack(fighter),
        fighter.getMaxHealth() <= 0.0F ? 0.0F : fighter.getHealth() / fighter.getMaxHealth(),
        guild.finishing().declines(downed.getUuid()));
  }

  static boolean underMeleeAttack(final MobEntity fighter) {
    return GroupViews.foes(fighter).stream()
        .anyMatch(foe -> Powers.foe(foe) == fighter && inReach(foe, fighter));
  }

  private static boolean inReach(final LivingEntity foe, final LivingEntity fighter) {
    if (foe instanceof MobEntity mob) {
      return mob.isInAttackRange(fighter);
    }
    return foe instanceof PlayerEntity player
        && player.distanceTo(fighter) <= player.getEntityInteractionRange();
  }

  private static boolean helpless(final LivingEntity entity) {
    return entity.isAlive() && Vampires.isVampire(entity) && Downed.helpless(entity);
  }

  private boolean stillDown(final UUID id) {
    return hunter.getWorld() instanceof ServerWorld world
        && world.getEntity(id) instanceof LivingEntity living
        && helpless(living);
  }

  private double followRange() {
    return hunter.getAttributeValue(EntityAttributes.GENERIC_FOLLOW_RANGE);
  }

  private int giveUpHits() {
    return HunterBuilds.build(hunter.getRegistryManager()).duelling().finishGiveUpHits();
  }
}
