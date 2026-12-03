package com.grahambartley.nightborn.balance;

import java.util.Map;
import java.util.TreeMap;

public record SideStats(
    int fighters,
    double spawnHealth,
    double healed,
    double taken,
    long standingTicks,
    long reachTicks,
    long weakenedTicks,
    long heavyWeakenedTicks,
    int returns,
    double focusSum,
    int focusSamples,
    double dealt,
    double windowDamage,
    int casts,
    Map<String, Integer> powers,
    Map<String, Double> takenByType) {

  public static final int HEAVY_WEAKENED = 50;
  static final double TICKS_A_MINUTE = 20.0 * 60.0;

  public static final SideStats NONE =
      new SideStats(0, 0.0, 0.0, 0.0, 0L, 0L, 0L, 0L, 0, 0.0, 0, 0.0, 0.0, 0, Map.of(), Map.of());

  public SideStats {
    powers = Map.copyOf(powers);
    takenByType = Map.copyOf(takenByType);
  }

  public SideStats plus(final SideStats more) {
    final Map<String, Integer> castsById = new TreeMap<>(powers);
    more.powers.forEach((id, count) -> castsById.merge(id, count, Integer::sum));
    final Map<String, Double> byType = new TreeMap<>(takenByType);
    more.takenByType.forEach((id, amount) -> byType.merge(id, amount, Double::sum));
    return new SideStats(
        fighters + more.fighters,
        spawnHealth + more.spawnHealth,
        healed + more.healed,
        taken + more.taken,
        standingTicks + more.standingTicks,
        reachTicks + more.reachTicks,
        weakenedTicks + more.weakenedTicks,
        heavyWeakenedTicks + more.heavyWeakenedTicks,
        returns + more.returns,
        focusSum + more.focusSum,
        focusSamples + more.focusSamples,
        dealt + more.dealt,
        windowDamage + more.windowDamage,
        casts + more.casts,
        castsById,
        byType);
  }

  public double averageSpawnHealth() {
    return share(spawnHealth, fighters);
  }

  public double healedShare() {
    return share(healed, taken);
  }

  public double reachShare() {
    return share(reachTicks, standingTicks);
  }

  public double weakenedShare() {
    return share(weakenedTicks, standingTicks);
  }

  public double heavyWeakenedShare() {
    return share(heavyWeakenedTicks, standingTicks);
  }

  public double returnsPerFighter() {
    return share(returns, fighters);
  }

  public double attackersPerTarget() {
    return share(focusSum, focusSamples);
  }

  public double windowShare() {
    return share(windowDamage, dealt);
  }

  public double castsPerFighter() {
    return share(casts, fighters);
  }

  public double castsPerFighterMinute() {
    return share(casts, standingTicks / TICKS_A_MINUTE);
  }

  public double powerPerFighterMinute(final String power) {
    return share(powers.getOrDefault(power, 0), standingTicks / TICKS_A_MINUTE);
  }

  private static double share(final double part, final double whole) {
    return whole <= 0.0 ? 0.0 : part / whole;
  }
}
