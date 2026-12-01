package com.grahambartley.nightborn.guild;

public final class MasterDuty {

  static final double SETTLED = 0.1;

  private MasterDuty() {}

  public static boolean settled(final int settleTicks, final double distanceSq) {
    return settleTicks <= 0 || distanceSq <= SETTLED * SETTLED;
  }

  public static boolean closesCounter(final boolean vampireCustomer, final boolean fighting) {
    return vampireCustomer || fighting;
  }
}
