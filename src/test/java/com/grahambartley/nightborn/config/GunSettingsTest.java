package com.grahambartley.nightborn.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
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

  @ParameterizedTest(name = "{0}, {1}, {2}: {3}, {4}, {5}")
  @CsvSource({"40, 10, 8, 40, 10, 8", "-1, 0, -1, 0, 1, 0", "201, 201, 33, 200, 200, 32"})
  @DisplayName("the constructor clamps values into bounds")
  void clamps(
      final int stagger,
      final int ground,
      final int clear,
      final int staggerAfter,
      final int groundAfter,
      final int clearAfter) {
    final GunSettings settings = new GunSettings(stagger, ground, clear);
    assertEquals(staggerAfter, settings.pistolStaggerTicks());
    assertEquals(groundAfter, settings.musketoonGroundTicks());
    assertEquals(clearAfter, settings.musketoonClearBlocks());
  }
}
