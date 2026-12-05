package com.grahambartley.nightborn.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class TrickSettingsTest {

  static Stream<Setting<?>> settings() {
    return TrickSettings.SETTINGS.stream();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("settings")
  @DisplayName("every trick weapon setting sits in the gear section and reads its default")
  void ownsItsSettings(final Setting<?> setting) {
    assertEquals(GearSettings.SECTION, setting.section());
    assertEquals(setting.defaultValue(), setting.get(NightbornConfig.DEFAULTS));
  }

  @Test
  @DisplayName("the defaults are the issue's numbers")
  void defaults() {
    assertEquals(new TrickSettings(6, 10, 10), NightbornConfig.DEFAULTS.tricks());
  }

  @ParameterizedTest(name = "{0}, {1}, {2} clamps to {3}, {4}, {5}")
  @CsvSource({"0, -1, -1, 1, 0, 0", "41, 41, 41, 40, 40, 40", "6, 10, 10, 6, 10, 10"})
  @DisplayName("the constructor clamps values into bounds")
  void clamps(
      final int change,
      final int remember,
      final int strike,
      final int clampedChange,
      final int clampedRemember,
      final int clampedStrike) {
    assertEquals(
        new TrickSettings(clampedChange, clampedRemember, clampedStrike),
        new TrickSettings(change, remember, strike));
  }
}
