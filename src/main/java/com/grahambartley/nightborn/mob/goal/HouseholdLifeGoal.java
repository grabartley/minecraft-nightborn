package com.grahambartley.nightborn.mob.goal;

import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.court.BowTask;
import com.grahambartley.nightborn.mob.court.CourtHead;
import com.grahambartley.nightborn.mob.court.CourtTask;
import com.grahambartley.nightborn.mob.court.Deference;
import com.grahambartley.nightborn.mob.household.HouseholdPlanner;
import com.grahambartley.nightborn.mob.household.HouseholdTask;
import com.grahambartley.nightborn.mob.household.StandTask;
import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.server.world.ServerWorld;
import org.jetbrains.annotations.Nullable;

public class HouseholdLifeGoal extends Goal {

  static final int BOW_CHECK_TICKS = 20;

  private final VampireEntity vampire;
  @Nullable private HouseholdTask task;

  public HouseholdLifeGoal(final VampireEntity vampire) {
    this.vampire = vampire;
    setControls(EnumSet.of(Control.MOVE, Control.LOOK));
  }

  @Override
  public boolean shouldRunEveryTick() {
    return true;
  }

  @Override
  public boolean canStart() {
    return HouseholdPlanner.calm(vampire);
  }

  @Override
  public boolean shouldContinue() {
    return HouseholdPlanner.calm(vampire);
  }

  @Override
  public void start() {
    task = null;
  }

  @Override
  public void tick() {
    if (!(vampire.getWorld() instanceof ServerWorld world)) {
      return;
    }
    final long now = world.getTime();
    final Optional<VampireEntity> speaker = engagedBy(world, now);
    if (speaker.isPresent()) {
      endTask();
      vampire.getNavigation().stop();
      vampire.getLookControl().lookAt(speaker.get());
      return;
    }
    if (vampire.householdLife().grieving(now) && task != null && !(task instanceof StandTask)) {
      endTask();
    }
    if (vampire.age % BOW_CHECK_TICKS == 0
        && vampire.householdLife().mayBow(now)
        && !(task instanceof BowTask)) {
      bowToHead(now);
    }
    if (task == null || !task.tick()) {
      endTask();
      task = HouseholdPlanner.next(vampire, world, now);
    }
  }

  @Override
  public void stop() {
    endTask();
  }

  private void endTask() {
    if (task != null) {
      task.stop();
      task = null;
    }
  }

  private void bowToHead(final long now) {
    CourtHead.over(vampire)
        .filter(
            court ->
                Deference.bows(
                    vampire.squaredDistanceTo(court.head()),
                    court.court().bow().reach(),
                    vampire.householdLife().mayBow(now),
                    HouseholdPlanner.settled(vampire)
                        || vampire.householdLife().grieving(now)
                        || task instanceof CourtTask,
                    court.head().getTarget() != null || court.head().isSleeping()))
        .ifPresent(
            court -> {
              endTask();
              vampire.householdLife().bowed(now + court.court().bow().cooldownTicks());
              task = new BowTask(vampire, court.head(), court.court().bow());
            });
  }

  private Optional<VampireEntity> engagedBy(final ServerWorld world, final long now) {
    return vampire
        .householdLife()
        .engagement(now)
        .map(engagement -> world.getEntityById(engagement.partnerId()))
        .filter(VampireEntity.class::isInstance)
        .map(VampireEntity.class::cast);
  }
}
