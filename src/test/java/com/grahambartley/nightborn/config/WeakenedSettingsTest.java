package com.grahambartley.nightborn.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class WeakenedSettingsTest {

  static Stream<Setting<?>> settings() {
    return WeakenedSettings.SETTINGS.stream();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("settings")
  @DisplayName("every setting in the section belongs to it and reads its default")
  void ownsItsSettings(final Setting<?> setting) {
    assertEquals(WeakenedSettings.SECTION, setting.section());
    assertEquals(setting.defaultValue(), setting.get(NightbornConfig.DEFAULTS));
  }

  @Test
  @DisplayName("powers stop at half the cap by default")
  void powersStopAtHalf() {
    assertEquals(50, WeakenedSettings.POWERS_STOP_AT.get(NightbornConfig.DEFAULTS));
  }

  @Test
  @DisplayName("the constructor clamps values into bounds")
  void clamps() {
    assertEquals(new WeakenedSettings(0, 0, 1), new WeakenedSettings(-1, -1, 0));
    assertEquals(new WeakenedSettings(90, 90, 100), new WeakenedSettings(100, 100, 200));
  }
}
