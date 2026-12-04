package com.grahambartley.nightborn.client.anim;

import com.grahambartley.nightborn.ward.CrucifixRaise;

public final class CrucifixCue {

  public enum Act {
    NONE,
    START,
    STOP
  }

  public record Decision(Act act, long shown) {}

  private CrucifixCue() {}

  public static Decision decide(final CrucifixRaise raise, final long now, final long shown) {
    final boolean newRaise = raise.raisedUntil() > shown;
    if (raise.raised(now) && newRaise) {
      return new Decision(Act.START, raise.raisedUntil());
    }
    if (shown == 0L || raise.raised(now)) {
      return new Decision(Act.NONE, shown);
    }
    return new Decision(Act.STOP, 0L);
  }

  public static boolean owns(final String clip) {
    return CrucifixRaise.RIGHT_CLIP.equals(clip) || CrucifixRaise.LEFT_CLIP.equals(clip);
  }
}
