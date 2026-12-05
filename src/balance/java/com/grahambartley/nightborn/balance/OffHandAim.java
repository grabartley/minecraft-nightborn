package com.grahambartley.nightborn.balance;

public final class OffHandAim {

  public enum Act {
    FIRE,
    RELOAD,
    WAIT
  }

  private OffHandAim() {}

  public static Act decide(
      final boolean loaded,
      final boolean windingUp,
      final boolean inSight,
      final boolean inRange,
      final boolean boltsLeft,
      final boolean foeInReach) {
    if (loaded) {
      return windingUp && inSight && inRange ? Act.FIRE : Act.WAIT;
    }
    return boltsLeft && !foeInReach ? Act.RELOAD : Act.WAIT;
  }
}
