package com.grahambartley.nightborn.mob.court;

import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.household.Countdown;
import com.grahambartley.nightborn.mob.household.HouseholdTask;

public final class BowTask implements HouseholdTask {

  static final int BOW_TICKS = 50;

  private final VampireEntity vampire;
  private final VampireEntity head;
  private final String clip;
  private final Countdown bowing = new Countdown(BOW_TICKS);
  private boolean shown;

  public BowTask(final VampireEntity vampire, final VampireEntity head, final String clip) {
    this.vampire = vampire;
    this.head = head;
    this.clip = clip;
  }

  @Override
  public boolean tick() {
    vampire.getNavigation().stop();
    vampire.getLookControl().lookAt(head);
    if (!shown) {
      shown = true;
      vampire.showAction(clip);
    }
    return head.isAlive() && bowing.running();
  }
}
