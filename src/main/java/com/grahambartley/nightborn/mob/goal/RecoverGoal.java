package com.grahambartley.nightborn.mob.goal;

import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.hold.HoldState;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.mob.brain.GroupViews;
import com.grahambartley.nightborn.mob.brain.Intent;
import com.grahambartley.nightborn.mob.brain.IntentGoal;
import com.grahambartley.nightborn.mob.brain.TargetSigns;
import com.grahambartley.nightborn.mob.combat.CheckPace;
import com.grahambartley.nightborn.mob.combat.Recovery;
import com.grahambartley.nightborn.mob.combat.Retreat;
import com.grahambartley.nightborn.mob.stage.StageRecovery;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.ward.CrucifixRaising;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.NoPenaltyTargeting;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

public class RecoverGoal extends Goal implements IntentGoal {

  static final int SEARCHES = 6;
  static final int SEARCH_HEIGHT = 6;
  static final float LOOK_TURN = 30.0F;

  private final PathAwareEntity mob;
  private final Supplier<StageRecovery> recovery;
  private final BooleanSupplier retreating;
  private boolean active;
  private long restUntil;
  private int ticks;
  private float startHealth;
  private List<LivingEntity> seen = List.of();
  private boolean foeNear;
  private long nextLook;

  public RecoverGoal(
      final PathAwareEntity mob,
      final Supplier<StageRecovery> recovery,
      final BooleanSupplier retreating) {
    this.mob = mob;
    this.recovery = recovery;
    this.retreating = retreating;
    setControls(EnumSet.of(Control.MOVE, Control.LOOK));
  }

  public boolean active() {
    return active;
  }

  @Override
  public boolean canStart() {
    final boolean held = Holds.still(mob);
    final HoldState hold = Holds.state(mob);
    final long now = mob.getWorld().getTime();
    final LivingEntity target = mob.getTarget();
    if (target == null || held || Downed.state(mob) != null || retreating.getAsBoolean()) {
      return false;
    }
    return Recovery.starts(
        recovery.get(),
        now < restUntil,
        TargetSigns.warding(
            CrucifixRaising.raised(target),
            mob.distanceTo(target),
            ServerConfigService.current().wards().crucifixRange()),
        Recovery.freed(hold.until(), now, CheckPace.TICKS),
        Retreat.healthPercent(mob.getHealth(), mob.getMaxHealth()),
        Recovery.hurtLately(mob.age, mob.getLastAttackedTime()));
  }

  @Override
  public boolean shouldContinue() {
    look();
    return Downed.state(mob) == null
        && !retreating.getAsBoolean()
        && !Recovery.ends(
            recovery.get(),
            Recovery.gainedPercent(startHealth, mob.getHealth(), mob.getMaxHealth()),
            ticks,
            foeNear);
  }

  @Override
  public boolean shouldRunEveryTick() {
    return true;
  }

  @Override
  public void start() {
    active = true;
    ticks = 0;
    startHealth = mob.getHealth();
    nextLook = 0;
    look();
    move();
  }

  @Override
  public void tick() {
    ticks++;
    look();
    seen.stream()
        .filter(LivingEntity::isAlive)
        .min(Comparator.comparingDouble(mob::squaredDistanceTo))
        .ifPresent(foe -> mob.getLookControl().lookAt(foe, LOOK_TURN, LOOK_TURN));
    if (mob.getNavigation().isIdle()
        && Recovery.misfit(distances(seen, mob.getPos()), recovery.get()) > 0.0) {
      move();
    }
  }

  @Override
  public void stop() {
    active = false;
    restUntil = mob.getWorld().getTime() + Recovery.restTicks(recovery.get());
    mob.getNavigation().stop();
  }

  @Override
  public Intent intent() {
    return Intent.RECOVER;
  }

  private void look() {
    final long now = mob.getWorld().getTime();
    if (now < nextLook) {
      return;
    }
    nextLook = CheckPace.next(now);
    final List<LivingEntity> foes = GroupViews.foes(mob);
    foeNear = Recovery.foeNear(distances(foes, mob.getPos()), recovery.get());
    seen = foes.stream().filter(mob::canSee).toList();
  }

  private void move() {
    if (seen.isEmpty()) {
      return;
    }
    final Vec3d spot = spot(seen);
    if (spot != null) {
      mob.getNavigation()
          .startMovingTo(
              spot.x, spot.y, spot.z, Retreat.speed(ServerConfigService.current().combat()));
    }
  }

  @Nullable
  private Vec3d spot(final List<LivingEntity> seen) {
    final Vec3d from = centre(seen);
    final StageRecovery numbers = recovery.get();
    Vec3d best = null;
    double bestMisfit = Double.MAX_VALUE;
    for (int search = 0; search < SEARCHES && bestMisfit > 0.0; search++) {
      final Vec3d found = NoPenaltyTargeting.findFrom(mob, numbers.far(), SEARCH_HEIGHT, from);
      if (found != null) {
        final double misfit = Recovery.misfit(distances(seen, found), numbers);
        if (misfit < bestMisfit) {
          best = found;
          bestMisfit = misfit;
        }
      }
    }
    return best;
  }

  private static Vec3d centre(final List<LivingEntity> foes) {
    Vec3d sum = Vec3d.ZERO;
    for (final LivingEntity foe : foes) {
      sum = sum.add(foe.getPos());
    }
    return sum.multiply(1.0 / foes.size());
  }

  private static List<Double> distances(final List<LivingEntity> foes, final Vec3d at) {
    return foes.stream().map(foe -> foe.getPos().distanceTo(at)).toList();
  }
}
