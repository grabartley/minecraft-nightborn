package com.grahambartley.nightborn.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class CoreSettingsTest {

  static Stream<Setting<?>> settings() {
    return CoreSettings.SETTINGS.stream();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("settings")
  @DisplayName("every setting in the section belongs to it and reads its default")
  void ownsItsSettings(final Setting<?> setting) {
    assertEquals(CoreSettings.SECTION, setting.section());
    assertEquals(setting.defaultValue(), setting.get(NightbornConfig.DEFAULTS));
  }

  @Test
  @DisplayName("the constructor clamps values into bounds")
  void clamps() {
    assertEquals(
        new CoreSettings(0, 4, 0, 0, 0, 1, 0, 0, 1, 1, 1, 1),
        new CoreSettings(-1, 3, -1, -1, -1, 0, -1, -1, 0, 0, 0, 0));
    assertEquals(
        new CoreSettings(20, 40, 100, 60, 100, 60, 100, 100, 600, 600, 600, 100),
        new CoreSettings(21, 41, 101, 61, 101, 61, 101, 101, 601, 601, 601, 101));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({
    "bareHandDamage, 3",
    "strikeTicks, 16",
    "strikeHealPercent, 30",
    "regainDelaySeconds, 3",
    "regainHealthTenths, 10",
    "regainHealthPerBlood, 6",
    "nightSpeed, 20",
    "nightJump, 20",
    "levitationDrainSeconds, 120",
    "batDrainSeconds, 30",
    "batSprintDrainSeconds, 15",
    "batHeavyDamage, 6"
  })
  @DisplayName(
      "each core setting starts at its default, with a strike every sixteen ticks, levitation"
          + " costing a blood every two minutes and bat form one every thirty seconds, or fifteen"
          + " at a sprint")
  void defaults(final String key, final int value) {
    assertEquals(
        value,
        CoreSettings.SETTINGS.stream()
            .filter(setting -> setting.key().equals(key))
            .findFirst()
            .orElseThrow()
            .defaultValue());
  }
}
