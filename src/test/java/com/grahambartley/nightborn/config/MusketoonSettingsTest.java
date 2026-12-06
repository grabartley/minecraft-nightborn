package com.grahambartley.nightborn.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class MusketoonSettingsTest {

  static Stream<Setting<?>> settings() {
    return MusketoonSettings.SETTINGS.stream();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("settings")
  @DisplayName("every musketoon setting sits in the gear section and reads its default")
  void ownsItsSettings(final Setting<?> setting) {
    assertEquals(GearSettings.SECTION, setting.section());
    assertEquals(setting.defaultValue(), setting.get(NightbornConfig.DEFAULTS));
  }

  @Test
  @DisplayName("the defaults are the issue's numbers")
  void defaults() {
    assertEquals(
        new MusketoonSettings(8, 2, 4, 8, 12, 8, 14, 4, 150, 30, 60, 10, 8, 10, 240, 6, 4, 6),
        NightbornConfig.DEFAULTS.musketoon());
  }

  @ParameterizedTest(name = "true {0}, quarter {1}, spent {2}: quarter {3}, spent {4}")
  @CsvSource({"4, 8, 12, 8, 12", "4, 3, 2, 5, 6", "10, 10, 10, 11, 12"})
  @DisplayName("the ranges always run true, then quarter, then spent")
  void rangesInOrder(
      final int trueBlocks,
      final int quarterBlocks,
      final int spentBlocks,
      final int quarter,
      final int spent) {
    final MusketoonSettings settings =
        new MusketoonSettings(
            8,
            2,
            trueBlocks,
            quarterBlocks,
            spentBlocks,
            8,
            14,
            4,
            150,
            30,
            60,
            10,
            8,
            10,
            240,
            6,
            4,
            6);
    assertEquals(quarter, settings.quarterBlocks());
    assertEquals(spent, settings.spentBlocks());
  }

  @ParameterizedTest(name = "crowded {0}: cone {1}, kick {2}")
  @CsvSource({"false, 8, 0.3", "true, 14, 0.6"})
  @DisplayName("a full other hand widens the cone and doubles the kick")
  void crowded(final boolean crowded, final int cone, final double kick) {
    final MusketoonSettings settings = NightbornConfig.DEFAULTS.musketoon();
    assertEquals(cone, settings.cone(crowded));
    assertEquals(kick, settings.kickBlocks(crowded), 1.0E-9);
    assertEquals(1.5, settings.knockbackBlocks(), 1.0E-9);
  }

  @ParameterizedTest(name = "cone {0}, crowded {1}: crowded {2}")
  @CsvSource({"8, 14, 14", "20, 10, 20", "0, 0, 0"})
  @DisplayName("a full hand never tightens the cone or softens the kick")
  void crowdedNeverTighter(final int cone, final int crowdedCone, final int expected) {
    final MusketoonSettings settings =
        new MusketoonSettings(
            8, 2, 4, 8, 12, cone, crowdedCone, 4, 150, 60, 30, 10, 8, 10, 240, 6, 4, 6);
    assertEquals(expected, settings.crowdedCone());
    assertEquals(60, settings.crowdedKickHundredths());
  }
}
