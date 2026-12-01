package com.grahambartley.nightborn.mob.court;

import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.household.Countdown;
import com.grahambartley.nightborn.mob.household.HouseholdTask;
import com.grahambartley.nightborn.mob.household.Walk;

public final class CourtTask implements HouseholdTask {

  static final int GIVE_UP_TICKS = 400;

  private final VampireEntity vampire;
  private final VampireEntity head;
  private final double reach;
  private final Walk walk;
  private final Countdown waiting;
  private final Countdown approach = new Countdown(GIVE_UP_TICKS);
  private boolean arrived;

  public CourtTask(
      final VampireEntity vampire, final VampireEntity head, final double reach, final int ticks) {
    this.vampire = vampire;
    this.head = head;
    this.reach = reach;
    this.walk = new Walk(vampire);
    this.waiting = new Countdown(ticks);
  }

  @Override
  public boolean tick() {
    if (!head.isAlive() || head.isRemoved()) {
      return false;
    }
    vampire.getLookControl().lookAt(head);
    final boolean near = walk.toward(head.getPos(), reach);
    arrived |= near;
    if (!arrived && !approach.running()) {
      return false;
    }
    return waiting.running();
  }

  @Override
  public void stop() {
    vampire.getNavigation().stop();
  }
}
