package com.grahambartley.nightborn.mob.court;

public final class Tribute {

  public record Split(int giver, int leader) {}

  private Tribute() {}

  public static boolean carries(final boolean orderedOut, final boolean out) {
    return orderedOut && out;
  }

  public static boolean brings(final boolean carrying, final boolean out, final boolean atHome) {
    return carrying && !out && atHome;
  }

  public static boolean reaches(final double distanceSquared, final double reach) {
    return distanceSquared <= reach * reach;
  }

  public static Split split(final int giver, final int leader, final int gift, final int full) {
    final int given = Math.max(0, Math.min(gift, Math.min(giver, full - leader)));
    return new Split(giver - given, leader + given);
  }
}
