package com.grahambartley.nightborn.mob.court;

public final class Deference {

  private Deference() {}

  public static boolean bows(
      final double distanceSquared,
      final double reach,
      final boolean occupied,
      final boolean leaderBusy) {
    return !occupied && !leaderBusy && distanceSquared <= reach * reach;
  }
}
