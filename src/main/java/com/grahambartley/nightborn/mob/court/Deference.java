package com.grahambartley.nightborn.mob.court;

public final class Deference {

  private Deference() {}

  public static boolean bows(
      final double distanceSquared,
      final double reach,
      final boolean cooledDown,
      final boolean settled,
      final boolean leaderBusy) {
    return cooledDown && !settled && !leaderBusy && distanceSquared <= reach * reach;
  }
}
