package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SideStatsTest {

  private static SideStats stats(final int fighters, final double health, final int casts) {
    return new SideStats(
        fighters,
        health,
        2.0,
        8.0,
        1200L,
        600L,
        300L,
        120L,
        2,
        3.0,
        2,
        25.0,
        10.0,
        casts,
        Map.of("nightborn:core/blood_rush", casts),
        Map.of("minecraft:mob_attack", 8.0));
  }

  @ParameterizedTest(name = "{0} fighters at {1} health plus {2} at {3} average {4}")
  @CsvSource({"1, 60, 1, 40, 50.0", "2, 48, 0, 0, 24.0", "0, 0, 0, 0, 0.0"})
  void plus(
      final int fighters,
      final double health,
      final int moreFighters,
      final double moreHealth,
      final double average) {
    final SideStats sum = stats(fighters, health, 1).plus(stats(moreFighters, moreHealth, 2));
    assertEquals(average, sum.averageSpawnHealth(), 1e-9);
    assertEquals(3, sum.casts());
    assertEquals(3, sum.powers().get("nightborn:core/blood_rush"));
    assertEquals(16.0, sum.takenByType().get("minecraft:mob_attack"), 1e-9);
    assertEquals(0.25, sum.healedShare(), 1e-9);
    assertEquals(0.5, sum.reachShare(), 1e-9);
    assertEquals(0.25, sum.weakenedShare(), 1e-9);
    assertEquals(0.1, sum.heavyWeakenedShare(), 1e-9);
    assertEquals(1.5, sum.attackersPerTarget(), 1e-9);
    assertEquals(0.4, sum.windowShare(), 1e-9);
  }

  @ParameterizedTest(name = "the empty side reports {0} for every share")
  @CsvSource({"0.0"})
  void none(final double zero) {
    final SideStats none = SideStats.NONE;
    assertEquals(zero, none.averageSpawnHealth());
    assertEquals(zero, none.healedShare());
    assertEquals(zero, none.castsPerFighter());
    assertEquals(zero, none.castsPerFighterMinute());
    assertEquals(zero, none.returnsPerFighter());
  }
}
