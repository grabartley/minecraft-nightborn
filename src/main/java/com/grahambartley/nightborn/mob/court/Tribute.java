package com.grahambartley.nightborn.mob.court;

public final class Tribute {

  public record Split(int giver, int leader) {}

  private Tribute() {}

  public static boolean carries(final boolean sworn, final boolean out, final boolean leads) {
    return !sworn && out && !leads;
  }

  public static boolean drops(
      final boolean atHome, final boolean leaderHere, final boolean leaderHungry) {
    return atHome && !(leaderHere && leaderHungry);
  }

  public static Split split(final int giver, final int leader, final int gift, final int full) {
    final int given = Math.max(0, Math.min(gift, Math.min(giver, full - leader)));
    return new Split(giver - given, leader + given);
  }
}
