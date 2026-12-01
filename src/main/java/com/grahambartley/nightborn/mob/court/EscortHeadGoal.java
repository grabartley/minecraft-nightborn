package com.grahambartley.nightborn.mob.court;

import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.home.NightRoutine;
import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.server.world.ServerWorld;

public class EscortHeadGoal extends Goal {

  static final double SPEED = 1.0;
  static final int REPATH_TICKS = 20;

  private final VampireEntity escort;
  private int repath;

  public EscortHeadGoal(final VampireEntity escort) {
    this.escort = escort;
    setControls(EnumSet.of(Control.MOVE, Control.LOOK));
  }

  @Override
  public boolean canStart() {
    return escort.getTarget() == null
        && !escort.isSleeping()
        && head()
            .filter(
                head ->
                    CourtHead.own(head)
                        .filter(
                            court ->
                                Escort.closesUp(
                                    escort.squaredDistanceTo(head), court.escortWithin()))
                        .isPresent())
            .isPresent();
  }

  @Override
  public boolean shouldContinue() {
    return canStart();
  }

  @Override
  public void start() {
    repath = 0;
  }

  @Override
  public void stop() {
    escort.getNavigation().stop();
  }

  @Override
  public void tick() {
    head()
        .ifPresent(
            head -> {
              escort.getLookControl().lookAt(head);
              if (--repath <= 0) {
                repath = getTickCount(REPATH_TICKS);
                escort.getNavigation().startMovingTo(head, SPEED);
              }
            });
  }

  private Optional<VampireEntity> head() {
    if (!(escort.getWorld() instanceof ServerWorld world)) {
      return Optional.empty();
    }
    final long night = NightRoutine.night(world.getTimeOfDay());
    final Optional<VampireEntity> head =
        escort
            .householdLife()
            .escorting(night)
            .map(world::getEntity)
            .filter(VampireEntity.class::isInstance)
            .map(VampireEntity.class::cast);
    if (escort.householdLife().escorting(night).isPresent()
        && Escort.released(
            head.filter(VampireEntity::isAlive).isPresent(),
            head.filter(found -> found.homeLife().out(found, found.hungry())).isPresent())) {
      escort.householdLife().stopEscorting();
      return Optional.empty();
    }
    return head;
  }
}
