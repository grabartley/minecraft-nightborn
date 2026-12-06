package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.faith.RebukeArc;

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
    return charging
        && aims
        && distance <= brace.reach()
        && RebukeArc.inFront(lookX, lookZ, toX, toZ, brace.arc());
  }

  public static boolean rested(final long lastStop, final long now, final int restTicks) {
    return now - lastStop >= restTicks;
  }
}
