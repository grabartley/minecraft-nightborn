package com.grahambartley.nightborn.client.anim;

import com.grahambartley.nightborn.ward.CrucifixRaise;

public final class CrucifixCue {

  public enum Act {
    NONE,
    START,
    STOP
  }

  public record Decision(Act act, long shown, int elapsedTicks) {}

  private CrucifixCue() {}

  public static Decision decide(
      final CrucifixRaise raise, final long now, final long shown, final int clipTicks) {
    if (raise.raised(now)) {
      if (shown == raise.raisedUntil()) {
        return new Decision(Act.NONE, shown, 0);
      }
      final long left = raise.raisedUntil() - now;
      return new Decision(
          Act.START,
          raise.raisedUntil(),
          (int) Math.max(0L, Math.min(clipTicks, clipTicks - left)));
    }
    if (shown == 0L) {
      return new Decision(Act.NONE, 0L, 0);
    }
    return new Decision(now < shown ? Act.STOP : Act.NONE, 0L, 0);
  }
}
