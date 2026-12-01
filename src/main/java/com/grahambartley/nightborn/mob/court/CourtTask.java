package com.grahambartley.nightborn.mob.court;

import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.household.Countdown;
import com.grahambartley.nightborn.mob.household.HouseholdTask;
import com.grahambartley.nightborn.mob.household.Walk;

public final class CourtTask implements HouseholdTask {

  private final VampireEntity vampire;
  private final VampireEntity head;
  private final double reach;
  private final Walk walk;
  private final Countdown waiting;
  private final Countdown approach;
  private boolean arrived;

  public CourtTask(
      final VampireEntity vampire,
      final VampireEntity head,
      final double reach,
      final int ticks,
      final int approachTicks) {
    this.vampire = vampire;
    this.head = head;
    this.reach = reach;
    this.walk = new Walk(vampire);
    this.waiting = new Countdown(ticks);
    this.approach = new Countdown(approachTicks);
  }

  @Override
  public boolean tick() {
    vampire.getLookControl().lookAt(head);
    arrived |= walk.toward(head.getPos(), reach);
    return Attendance.stays(
            head.isAlive() && !head.isRemoved(), arrived, arrived || approach.running())
        && waiting.running();
  }

  @Override
  public void stop() {
    vampire.getNavigation().stop();
  }
}
