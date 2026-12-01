package com.grahambartley.nightborn.mob.goal;

import com.grahambartley.nightborn.config.CombatSettings;
import com.grahambartley.nightborn.dismember.BodyRuleData;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.mob.brain.Intent;
import com.grahambartley.nightborn.mob.brain.IntentGoal;
import com.grahambartley.nightborn.mob.combat.Flight;
import com.grahambartley.nightborn.mob.combat.MaimedFlight;
import com.grahambartley.nightborn.mob.combat.MobFighter;
import com.grahambartley.nightborn.mob.combat.Retreat;
import com.grahambartley.nightborn.server.ServerConfigService;
import java.util.EnumSet;
import java.util.Optional;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.NoPenaltyTargeting;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

public class RetreatGoal extends Goal implements IntentGoal {

  static final int SEARCH_HEIGHT = 6;
  static final double HOMEWARD_ANGLE = Math.PI / 2.0;

  private final PathAwareEntity mob;
  private final IntSupplier retreatHealth;
  private final IntSupplier maimedFleeChance;
  private final Supplier<Optional<BlockPos>> refuge;
  private final Flight ownFlight = new Flight();
  @Nullable private LivingEntity threat;
  private int ticks;
  private long restUntil;

  public RetreatGoal(
      final PathAwareEntity mob,
      final IntSupplier retreatHealth,
      final IntSupplier maimedFleeChance,
      final Supplier<Optional<BlockPos>> refuge) {
    this.mob = mob;
    this.retreatHealth = retreatHealth;
    this.maimedFleeChance = maimedFleeChance;
    this.refuge = refuge;
    setControls(EnumSet.of(Control.MOVE));
  }

  public boolean active() {
    return threat != null;
  }

  public boolean wants() {
    final LivingEntity target = mob.getTarget();
    if (Downed.state(mob) != null) {
      return false;
    }
    judgeCut();
    if (target == null) {
      if (flight().fleeing() && !bleeding()) {
        flight().end();
      }
      return false;
    }
    return flight().fleeing()
        || Retreat.starts(
            health(),
            retreatHealth.getAsInt(),
            mob.getWorld().getTime() < restUntil,
            target.isHolding(stack -> stack.getItem() instanceof RangedWeaponItem));
  }

  @Override
  public boolean canStart() {
    return wants() && waypoint(mob.getTarget()) != null;
  }

  @Override
  public boolean shouldContinue() {
    if (threat == null || Downed.state(mob) != null) {
      return false;
    }
    judgeCut();
    if (!flight().fleeing()) {
      return !Retreat.ends(health(), retreatHealth.getAsInt(), ticks, settings());
    }
    if (MaimedFlight.ends(
        bleeding(),
        MaimedFlight.threatNear(
            threat.isAlive(), mob.distanceTo(threat), settings().retreatDistance()))) {
      flight().end();
      return false;
    }
    return true;
  }

  @Override
  public void start() {
    ticks = 0;
    threat = mob.getTarget();
    move();
  }

  @Override
  public void tick() {
    ticks++;
    if (mob.getNavigation().isIdle()) {
      move();
    }
  }

  @Override
  public void stop() {
    threat = null;
    restUntil = mob.getWorld().getTime() + Retreat.restTicks(settings());
    mob.getNavigation().stop();
  }

  private void judgeCut() {
    flight()
        .judge(
            Dismemberment.state(mob).lastCutAt(),
            () ->
                MaimedFlight.flees(
                    BodyRuleData.rule(mob.getRegistryManager(), mob.getType()).standsWhenMaimed(),
                    maimedFleeChance.getAsInt(),
                    mob.getRandom().nextDouble()));
  }

  private void move() {
    if (threat != null) {
      final Vec3d to = waypoint(threat);
      if (to != null) {
        mob.getNavigation().startMovingTo(to.x, to.y, to.z, Retreat.speed(settings()));
      }
    }
  }

  @Nullable
  private Vec3d waypoint(final LivingEntity from) {
    final int range = settings().retreatDistance();
    if (flight().fleeing()) {
      final Optional<Vec3d> home = refuge.get().map(Vec3d::ofBottomCenter);
      if (home.isPresent() && MaimedFlight.headsHome(mob.getPos(), from.getPos(), home.get())) {
        if (mob.getPos().isInRange(home.get(), range)) {
          return home.get();
        }
        final Vec3d homeward =
            NoPenaltyTargeting.findTo(mob, range, SEARCH_HEIGHT, home.get(), HOMEWARD_ANGLE);
        if (homeward != null) {
          return homeward;
        }
      }
    }
    return NoPenaltyTargeting.findFrom(mob, range, SEARCH_HEIGHT, from.getPos());
  }

  private Flight flight() {
    return mob instanceof MobFighter fighter && fighter.mobFighting() != null
        ? fighter.mobFighting().flight()
        : ownFlight;
  }

  private boolean bleeding() {
    return Dismemberment.state(mob).bleeding(mob.getWorld().getTime());
  }

  private int health() {
    return Retreat.healthPercent(mob.getHealth(), mob.getMaxHealth());
  }

  private static CombatSettings settings() {
    return ServerConfigService.current().combat();
  }

  @Override
  public Intent intent() {
    return Intent.RETREAT;
  }
}
