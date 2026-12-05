package com.grahambartley.nightborn.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class CoatingSettingsTest {

  static Stream<Setting<?>> settings() {
    return CoatingSettings.SETTINGS.stream();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("settings")
  @DisplayName("every setting in the section belongs to it and reads its default")
  void ownsItsSettings(final Setting<?> setting) {
    assertEquals(CoatingSettings.SECTION, setting.section());
    assertEquals(setting.defaultValue(), setting.get(NightbornConfig.DEFAULTS));
  }

  static Stream<Arguments> holyWater() {
    return Stream.of(
        Arguments.of(CoatingSettings.HOLY_WATER_DAMAGE, 1),
        Arguments.of(CoatingSettings.HOLY_WATER_STRENGTH, 10));
  }

  @ParameterizedTest(name = "{0} defaults to {1}")
  @MethodSource("holyWater")
  @DisplayName("a holy water coating or blessing adds 1 damage and weakens by 10")
  void holyWaterDefaults(final IntSetting setting, final int value) {
    assertEquals(value, setting.defaultValue());
  }

  @Test
  @DisplayName("the constructor clamps values into bounds")
  void clamps() {
    assertEquals(
        new CoatingSettings(0, 1, 10, 0, 1, 0, 1, 10, 0, 1),
        new CoatingSettings(-1, -1, -1, -1, -1, -1, -1, -1, -1, -1));
    assertEquals(
        new CoatingSettings(19, 500, 3600, 100, 60, 19, 500, 3600, 100, 60),
        new CoatingSettings(99, 999, 9999, 999, 999, 99, 999, 9999, 999, 999));
  }
}
