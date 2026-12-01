package com.grahambartley.nightborn.mob.court;

public final class Leadership {

  private Leadership() {}

  public static boolean leads(final boolean head, final boolean hasCourt, final boolean sworn) {
    return head && hasCourt && !sworn;
  }

  public static boolean led(
      final boolean sameHome,
      final boolean sworn,
      final double distanceSquared,
      final int homeRadius) {
    return sameHome && !sworn && distanceSquared <= (double) homeRadius * homeRadius;
  }

  public static boolean awaitsOrders(
      final boolean courtHouse, final boolean checkTick, final boolean awakeHeadHere) {
    return courtHouse && (!checkTick || awakeHeadHere);
  }

  public static int outingChance(final boolean leads, final int courtChance, final int chance) {
    return leads ? courtChance : chance;
  }
}
