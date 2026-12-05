package com.grahambartley.nightborn.mob.goal;

import com.grahambartley.nightborn.mob.combat.WardStandOff;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.ward.CrucifixRaising;
import java.util.EnumSet;
import java.util.function.IntSupplier;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.util.math.Vec3d;

public final class WardStandOffGoal extends Goal {

  static final float LOOK_TURN = 30.0F;

  private final PathAwareEntity mob;
  private final double speed;
  private final IntSupplier standOff;

  public WardStandOffGoal(
      final PathAwareEntity mob, final double speed, final IntSupplier standOff) {
    this.mob = mob;
    this.speed = speed;
    this.standOff = standOff;
    setControls(EnumSet.of(Control.MOVE, Control.LOOK));
  }

  @Override
  public boolean canStart() {
    final LivingEntity target = mob.getTarget();
    return target != null && warded(target);
  }

  @Override
  public boolean shouldContinue() {
    final LivingEntity target = mob.getTarget();
    return target != null && target.isAlive() && CrucifixRaising.raised(target);
  }

  @Override
  public void start() {
    moveAway();
  }

  @Override
  public void tick() {
    final LivingEntity target = mob.getTarget();
    if (target == null) {
      return;
    }
    mob.getLookControl().lookAt(target, LOOK_TURN, LOOK_TURN);
    if (mob.getNavigation().isIdle() && warded(target)) {
      moveAway();
    }
  }

  @Override
  public void stop() {
    mob.getNavigation().stop();
  }

  private boolean warded(final LivingEntity target) {
    return target.isAlive()
        && WardStandOff.wards(
            CrucifixRaising.raised(target),
            mob.getVisibilityCache().canSee(target),
            mob.distanceTo(target),
            ServerConfigService.current().wards().crucifixRange(),
            standOff.getAsInt());
  }

  private double reach() {
    return WardStandOff.reach(
        ServerConfigService.current().wards().crucifixRange(), standOff.getAsInt());
  }

  private void moveAway() {
    final LivingEntity target = mob.getTarget();
    if (target == null) {
      return;
    }
    final Vec3d spot = WardStandOff.spot(target.getPos(), mob.getPos(), reach());
    mob.getNavigation().startMovingTo(spot.x, spot.y, spot.z, speed);
  }
}
