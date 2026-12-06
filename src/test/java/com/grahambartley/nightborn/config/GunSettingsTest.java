package com.grahambartley.nightborn.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class GunSettingsTest {

  static Stream<Setting<?>> settings() {
    return GunSettings.SETTINGS.stream();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("settings")
  @DisplayName("every gun setting sits in the gear section and reads its default")
  void ownsItsSettings(final Setting<?> setting) {
    assertEquals(GearSettings.SECTION, setting.section());
    assertEquals(setting.defaultValue(), setting.get(NightbornConfig.DEFAULTS));
  }

  @Test
  @DisplayName("the defaults are the issue's numbers")
  void defaults() {
    assertEquals(
        new GunSettings(9, 16, 32, 130, 90, 20, 1, 6, 10, 20, 10, 8, 6, 33, 10, 10, true, 60),
        NightbornConfig.DEFAULTS.guns());
  }

  @Test
  @DisplayName("the constructor clamps values into bounds")
  void clamps() {
    assertEquals(
        new GunSettings(1, 1, 2, 30, 0, 1, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0, true, 1),
        new GunSettings(0, 0, 0, 0, -1, 0, -1, -1, -1, -1, 0, 0, 0, -1, -1, -1, true, 0));
    assertEquals(
        new GunSettings(
            40, 64, 128, 1200, 200, 64, 30, 45, 100, 200, 200, 200, 200, 300, 100, 100, false, 600),
        new GunSettings(
            41, 65, 129, 1201, 201, 65, 31, 46, 101, 201, 201, 201, 201, 301, 101, 101, false,
            601));
  }

  @ParameterizedTest(name = "true {0}, spent {1}: {2}")
  @CsvSource({"16, 32, 32", "16, 10, 17", "64, 2, 65"})
  @DisplayName("a ball is always spent past its true range")
  void spentPastTrue(final int trueBlocks, final int spentBlocks, final int expected) {
    assertEquals(expected, settings(trueBlocks, spentBlocks, 1, 6).pistolSpentBlocks());
  }

  @ParameterizedTest(name = "steady {0}, shaken {1}: {2}")
  @CsvSource({"1, 6, 6", "5, 2, 5", "0, 0, 0"})
  @DisplayName("a shaken aim is never tighter than a steady one")
  void shakenNoTighter(final int steady, final int shaken, final int expected) {
    assertEquals(expected, settings(16, 32, steady, shaken).pistolShakenSpread());
  }

  private static GunSettings settings(
      final int trueBlocks, final int spentBlocks, final int steady, final int shaken) {
    return new GunSettings(
        9,
        trueBlocks,
        spentBlocks,
        160,
        40,
        20,
        steady,
        shaken,
        10,
        20,
        10,
        8,
        6,
        33,
        10,
        10,
        true,
        60);
  }
}
