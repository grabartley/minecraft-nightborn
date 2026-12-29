package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.enchant.EnchantedValues;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import net.minecraft.item.ItemStack;

public final class GunEnchantments {

  private static final double STEADY_HAND_SPREAD = 0.25;
  private static final double STEADY_HAND_CONE = 0.1;
  private static final double CLEAN_BORE_SHOTS = 0.2;

  private GunEnchantments() {}

  public static GunStats applied(final ItemStack gun, final GunStats stats) {
    return applied(
        stats,
        Math.round(EnchantedValues.apply(gun, EnchantedValues.STEADY_HAND, 0.0F)),
        Math.round(EnchantedValues.apply(gun, EnchantedValues.CLEAN_BORE, 0.0F)));
  }

  private static GunStats applied(final GunStats stats, final int steadyHand, final int cleanBore) {
    GunStats applied = stats;
    if (steadyHand > 0) {
      applied =
          applied
              .with(GunStat.MOVING_SPREAD, steadied(stats, GunStat.MOVING_SPREAD, steadyHand))
              .with(
                  GunStat.AIMED_MOVING_SPREAD,
                  steadied(stats, GunStat.AIMED_MOVING_SPREAD, steadyHand))
              .with(
                  GunStat.CONE,
                  stats.get(GunStat.CONE) * Math.max(0.0, 1.0 - STEADY_HAND_CONE * steadyHand));
    }
    if (cleanBore > 0) {
      final double stretch = 1.0 + CLEAN_BORE_SHOTS * cleanBore;
      applied =
          applied
              .with(GunStat.CLEAN_SHOTS, Math.round(stats.get(GunStat.CLEAN_SHOTS) * stretch))
              .with(GunStat.FOULED_SHOTS, Math.round(stats.get(GunStat.FOULED_SHOTS) * stretch));
    }
    return applied;
  }

  private static double steadied(final GunStats stats, final GunStat spread, final int steadyHand) {
    final double steady = stats.get(GunStat.AIMED_SPREAD);
    final double shaken = Math.max(0.0, stats.get(spread) - steady);
    return stats.get(spread) - shaken * Math.min(1.0, STEADY_HAND_SPREAD * steadyHand);
  }
}
