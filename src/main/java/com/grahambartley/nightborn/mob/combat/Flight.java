package com.grahambartley.nightborn.mob.combat;

import com.grahambartley.nightborn.dismember.BodyState;
import java.util.function.BooleanSupplier;

public final class Flight {

  private long judgedCut = BodyState.NEVER;
  private boolean fleeing;

  public boolean fleeing() {
    return fleeing;
  }

  public void judge(final long lastCutAt, final long now, final BooleanSupplier flees) {
    if (MaimedFlight.judges(lastCutAt, judgedCut, now)) {
      judgedCut = lastCutAt;
      fleeing |= flees.getAsBoolean();
    }
  }

  public void end() {
    fleeing = false;
  }
}
