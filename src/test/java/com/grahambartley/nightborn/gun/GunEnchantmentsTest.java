package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GunEnchantmentsTest {

  private static final double EXACT = 1.0E-9;

  @ParameterizedTest(name = "steady {0}, shaken {1}, level {2}: {3}")
  @CsvSource({"1, 6, 0, 6", "1, 6, 1, 4.75", "1, 6, 3, 2.25", "1, 6, 4, 1", "1, 6, 9, 1"})
  @DisplayName("Steady Hand closes the gap between a shaken aim and a steady one")
  void steadyHandAim(
      final double steady, final double shaken, final int level, final double expected) {
    final GunStats stats =
        GunStats.DEFAULTS.with(GunStat.AIMED_SPREAD, steady).with(GunStat.MOVING_SPREAD, shaken);
    final GunStats applied = GunEnchantments.applied(stats, level, 0);
    assertEquals(expected, applied.get(GunStat.MOVING_SPREAD), EXACT);
    assertEquals(steady, applied.get(GunStat.AIMED_SPREAD), EXACT);
  }

  @ParameterizedTest(name = "steady {0}, aimed on the move {1}, level {2}: {3}")
  @CsvSource({"1, 6, 1, 4.75", "1, 6, 3, 2.25", "1, 6, 4, 1", "1, 0, 3, 0"})
  @DisplayName("Steady Hand steadies an aim on the move, and leaves a gun without that stat alone")
  void steadyHandOnTheMove(
      final double steady, final double moving, final int level, final double expected) {
    final GunStats stats =
        GunStats.DEFAULTS
            .with(GunStat.AIMED_SPREAD, steady)
            .with(GunStat.AIMED_MOVING_SPREAD, moving);
    assertEquals(
        expected, GunEnchantments.applied(stats, level, 0).get(GunStat.AIMED_MOVING_SPREAD), EXACT);
  }

  @ParameterizedTest(name = "cone {0}, level {1}: {2}")
  @CsvSource({"8, 0, 8", "8, 1, 7.2", "14, 3, 9.8", "10, 10, 0", "10, 12, 0"})
  @DisplayName("Steady Hand tightens a cone of shot by a tenth a level, never past a straight line")
  void steadyHandCone(final double cone, final int level, final double expected) {
    final GunStats stats = GunStats.DEFAULTS.with(GunStat.CONE, cone);
    assertEquals(expected, GunEnchantments.applied(stats, level, 0).get(GunStat.CONE), EXACT);
  }

  @ParameterizedTest(name = "{0} clean and {1} fouled, level {2}: {3} and {4}")
  @CsvSource({"10, 8, 0, 10, 8", "10, 8, 1, 12, 10", "10, 8, 3, 16, 13", "6, 4, 2, 8, 6"})
  @DisplayName("Clean Bore stretches the clean and the fouled shots by a fifth a level")
  void cleanBore(
      final int clean,
      final int fouled,
      final int level,
      final int cleanAfter,
      final int fouledAfter) {
    final GunStats stats =
        GunStats.DEFAULTS.with(GunStat.CLEAN_SHOTS, clean).with(GunStat.FOULED_SHOTS, fouled);
    final GunStats applied = GunEnchantments.applied(stats, 0, level);
    assertEquals(cleanAfter, applied.integer(GunStat.CLEAN_SHOTS));
    assertEquals(fouledAfter, applied.integer(GunStat.FOULED_SHOTS));
  }
}
