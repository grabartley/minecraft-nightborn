package com.grahambartley.nightborn.skill;

import java.util.Collection;

public final class PowerGifts {

  public static final double MOST_COOLDOWN_CUT = PowerGift.MOST_COOLDOWN_CUT;

  private PowerGifts() {}

  public static int blood(final int base, final double ownGift, final int branchCut) {
    final int ownOff = (int) Math.round(Math.min(0.0, ownGift));
    if (base <= 0 || ownOff == 0 && branchCut <= 0) {
      return base;
    }
    return Math.max(1, base + ownOff - Math.max(0, branchCut));
  }

  public static double cooldown(
      final double general, final double ownShare, final double branchCut) {
    return Math.max(1.0 - MOST_COOLDOWN_CUT, general * ownShare * (1.0 - Math.max(0.0, branchCut)));
  }

  public static int bloodCut(final Collection<PowerGift> gifts) {
    return gifts.stream().mapToInt(PowerGift::bloodCut).sum();
  }

  public static double branchCooldown(final double branchCut) {
    return cooldown(1.0, 1.0, branchCut);
  }

  public static boolean refundsOnDodge(final Collection<PowerGift> gifts) {
    return gifts.stream().anyMatch(PowerGift::dodgeRefund);
  }

  public static double cooldownCut(final Collection<PowerGift> gifts) {
    return Math.min(MOST_COOLDOWN_CUT, gifts.stream().mapToDouble(PowerGift::cooldownCut).sum());
  }
}
