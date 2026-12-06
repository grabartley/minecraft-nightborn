package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.faith.RebukeArc;
import com.grahambartley.nightborn.slayer.GuardState;

public final class BraceRules {

  private BraceRules() {}

  public static boolean meets(
      final TrickBrace brace,
      final double distance,
      final boolean charging,
      final boolean aims,
      final double lookX,
      final double lookZ,
      final double toX,
      final double toZ) {
    return aims
        && GuardState.meets(distance, brace.reach(), charging)
        && RebukeArc.inFront(lookX, lookZ, toX, toZ, brace.arc());
  }

  public static boolean rested(final long lastStop, final long now, final int restTicks) {
    return now - lastStop >= restTicks;
  }
}
