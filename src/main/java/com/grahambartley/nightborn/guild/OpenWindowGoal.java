package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.guild.build.HunterBuilds;
import com.grahambartley.nightborn.guild.build.HunterDuelling;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.mob.brain.WindowTools;
import com.grahambartley.nightborn.mob.combat.CheckPace;
import com.grahambartley.nightborn.rank.RankBearer;
import java.util.EnumSet;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class OpenWindowGoal<T extends PathAwareEntity & KitWielder & RankBearer>
    extends Goal {

  static final double SPEED = 1.0;
  static final double SETTLED = 0.75;
  static final int ON_THE_SPOT = 0;
  static final float LOOK_TURN = 30.0F;

  private final T hunter;
  private int ticks;
  private int waitTicks;
  private boolean spent;
  private boolean ready;
  private long nextLook;

  public OpenWindowGoal(final T hunter) {
    this.hunter = hunter;
    setControls(EnumSet.of(Control.MOVE, Control.LOOK));
  }

  @Override
  public boolean canStart() {
    final LivingEntity target = hunter.getTarget();
    if (target == null || !target.isAlive()) {
      return false;
    }
    final HunterDuelling duelling = duelling();
    waitTicks = duelling.openWaitTicks(hunter.shownRank());
    final boolean held = Holds.still(target);
    final boolean down = Downed.helpless(target);
    final double distance = hunter.distanceTo(target);
    if (!OpenWindow.near(waitTicks, held, down, distance, duelling.openWithin())) {
      spent = OpenWindow.spentWhileNear(spent, distance, duelling.openWithin());
      return false;
    }
    final boolean toolReady = toolReady();
    spent = OpenWindow.stillSpent(spent, toolReady, distance, duelling.openWithin());
    return OpenWindow.opens(
        waitTicks, toolReady, held, down, distance, duelling.openWithin(), spent);
  }

  @Override
  public boolean shouldContinue() {
    final LivingEntity target = hunter.getTarget();
    return target != null
        && target.isAlive()
        && OpenWindow.holds(
            ticks, waitTicks, toolReady(), Holds.still(target), Downed.helpless(target));
  }

  @Override
  public boolean shouldRunEveryTick() {
    return true;
  }

  @Override
  public void start() {
    ticks = 0;
  }

  @Override
  public void tick() {
    ticks++;
    final LivingEntity target = hunter.getTarget();
    if (target == null) {
      return;
    }
    hunter.getLookControl().lookAt(target, LOOK_TURN, LOOK_TURN);
    final float distance = duelling().openDistance();
    if (Math.abs(hunter.distanceTo(target) - distance) <= SETTLED) {
      hunter.getNavigation().stop();
      return;
    }
    final Vec3d away = hunter.getPos().subtract(target.getPos()).multiply(1.0, 0.0, 1.0);
    final Vec3d spot =
        target
            .getPos()
            .add(
                away.lengthSquared() < 1.0E-6
                    ? new Vec3d(distance, 0.0, 0.0)
                    : away.normalize().multiply(distance));
    hunter
        .getNavigation()
        .startMovingAlong(
            hunter.getNavigation().findPathTo(BlockPos.ofFloored(spot), ON_THE_SPOT), SPEED);
  }

  @Override
  public void stop() {
    spent = spent || OpenWindow.spentAfter(ticks, waitTicks);
    hunter.getNavigation().stop();
  }

  private boolean toolReady() {
    final long now = hunter.getWorld().getTime();
    if (now >= nextLook) {
      nextLook = CheckPace.next(now);
      ready = WindowTools.ready(hunter, hunter.tactics().actions());
    }
    return ready;
  }

  private HunterDuelling duelling() {
    return HunterBuilds.build(hunter.getRegistryManager()).duelling();
  }
}
