package com.grahambartley.nightborn.mob.goal;

import com.grahambartley.nightborn.config.CombatSettings;
import com.grahambartley.nightborn.dismember.BodyRuleData;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.Wounds;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

public class RetreatGoal extends Goal implements IntentGoal {

  static final int SEARCH_HEIGHT = 6;
  static final double HOMEWARD_ANGLE = Math.PI / 2.0;
  static final int SEARCHES = 3;
  static final double ARRIVED = 2.0;

  private final PathAwareEntity mob;
  private final MobFighter fighter;
  private final IntSupplier retreatHealth;
  private final IntSupplier maimedFleeChance;
  private final Supplier<Optional<BlockPos>> refuge;
  @Nullable private LivingEntity threat;
  private int ticks;
  private long restUntil;
  private int blockedTicks;

  public <T extends PathAwareEntity & MobFighter> RetreatGoal(
      final T mob,
      final IntSupplier retreatHealth,
      final IntSupplier maimedFleeChance,
      final Supplier<Optional<BlockPos>> refuge) {
    this.mob = mob;
    this.fighter = mob;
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
    final boolean resting = mob.getWorld().getTime() < restUntil;
    return flight().fleeing() && !resting
        || Retreat.starts(health(), retreatHealth.getAsInt(), resting);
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
    return switch (MaimedFlight.course(
        bleeding(),
        MaimedFlight.threatNear(
            threat.isAlive(), mob.distanceTo(threat), settings().retreatDistance()),
        MaimedFlight.wayOut(blockedTicks))) {
      case RUN -> true;
      case TURN_AT_BAY -> false;
      case SAFE -> {
        flight().end();
        yield false;
      }
    };
  }

  @Override
  public void start() {
    ticks = 0;
    blockedTicks = 0;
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
    if (MaimedFlight.rests(flight().fleeing(), MaimedFlight.wayOut(blockedTicks))) {
      restUntil = mob.getWorld().getTime() + Retreat.restTicks(settings());
    }
    mob.getNavigation().stop();
  }

  private void judgeCut() {
    flight()
        .judge(
            Dismemberment.state(mob).lastCutAt(),
            mob.getWorld().getTime(),
            () ->
                MaimedFlight.flees(
                    BodyRuleData.rule(mob.getRegistryManager(), mob.getType()).standsWhenMaimed(),
                    maimedFleeChance.getAsInt(),
                    mob.getRandom().nextDouble()));
  }

  private void move() {
    if (threat != null) {
      final Vec3d to = waypoint(threat);
      if (to != null
          && mob.getNavigation().startMovingTo(to.x, to.y, to.z, Retreat.speed(settings()))) {
        blockedTicks = 0;
      } else {
        blockedTicks++;
      }
    }
  }

  @Nullable
  private Vec3d waypoint(final LivingEntity from) {
    final int range = settings().retreatDistance();
    if (flight().fleeing()) {
      final Optional<Vec3d> home = refuge.get().map(Vec3d::ofBottomCenter);
      if (home.isPresent()
          && !mob.getPos().isInRange(home.get(), ARRIVED)
          && MaimedFlight.headsHome(mob.getPos(), from.getPos(), home.get())) {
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
    Vec3d away = null;
    for (int search = 0; away == null && search < SEARCHES; search++) {
      away = NoPenaltyTargeting.findFrom(mob, range, SEARCH_HEIGHT, from.getPos());
    }
    return away;
  }

  private Flight flight() {
    return fighter.mobFighting().flight();
  }

  private boolean bleeding() {
    return Wounds.bleeding(mob);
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
