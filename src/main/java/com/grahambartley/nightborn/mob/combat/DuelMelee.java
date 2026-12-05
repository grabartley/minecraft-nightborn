package com.grahambartley.nightborn.mob.combat;

public final class DuelMelee {

  private DuelMelee() {}

  public static boolean startsAtOnce(final boolean targetAlive, final boolean inReach) {
    return targetAlive && inReach;
  }
}
