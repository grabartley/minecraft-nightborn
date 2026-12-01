package com.grahambartley.nightborn.mob.court;

import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.household.Countdown;
import com.grahambartley.nightborn.mob.household.HouseholdTask;
import com.grahambartley.nightborn.mob.stage.CourtBow;

public final class BowTask implements HouseholdTask {

  private final VampireEntity vampire;
  private final VampireEntity head;
  private final String clip;
  private final Countdown bowing;
  private boolean shown;

  public BowTask(final VampireEntity vampire, final VampireEntity head, final CourtBow bow) {
    this.vampire = vampire;
    this.head = head;
    this.clip = bow.clip();
    this.bowing = new Countdown(bow.ticks());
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
