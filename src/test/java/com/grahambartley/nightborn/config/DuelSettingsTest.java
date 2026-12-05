package com.grahambartley.nightborn.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class DuelSettingsTest {

  static Stream<Setting<?>> settings() {
    return DuelSettings.SETTINGS.stream();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("settings")
  @DisplayName("every setting in the section belongs to it and reads its default")
  void ownsItsSettings(final Setting<?> setting) {
    assertEquals("duels", setting.section());
    assertEquals(setting.defaultValue(), setting.get(NightbornConfig.DEFAULTS));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("settings")
  @DisplayName("the whole-config list carries the duel settings")
  void isListedInTheConfig(final Setting<?> setting) {
    assertTrue(NightbornConfig.SETTINGS.contains(setting));
  }

  @ParameterizedTest(name = "{0} defaults to {1} within {2}..{3}")
  @CsvSource({
    "answerNights, 3, 1, 30",
    "repeatNights, 7, 0, 60",
    "duelReach, 6, 2, 32",
    "duelRadius, 8, 4, 32"
  })
  @DisplayName("each setting keeps its default and bounds")
  void defaultsAndBounds(final String key, final int value, final int min, final int max) {
    final IntSetting setting =
        (IntSetting)
            DuelSettings.SETTINGS.stream()
                .filter(s -> s.key().equals(key))
                .findFirst()
                .orElseThrow();
    assertEquals(value, setting.defaultValue());
    assertEquals(min, setting.min());
    assertEquals(max, setting.max());
  }

  @ParameterizedTest(name = "answer {0}, repeat {1}, reach {2}, radius {3}")
  @CsvSource({
    "0, -1, 1, 3, 1, 0, 2, 4",
    "1, 0, 2, 4, 1, 0, 2, 4",
    "3, 7, 6, 8, 3, 7, 6, 8",
    "30, 60, 32, 32, 30, 60, 32, 32",
    "99, 99, 99, 99, 30, 60, 32, 32"
  })
  @DisplayName("the challenge clock and the duel circle stay in range")
  void clamps(
      final int answer,
      final int repeat,
      final int reach,
      final int radius,
      final int answerKept,
      final int repeatKept,
      final int reachKept,
      final int radiusKept) {
    final DuelSettings settings = new DuelSettings(answer, repeat, reach, radius);
    assertEquals(answerKept, settings.answerNights());
    assertEquals(repeatKept, settings.repeatNights());
    assertEquals(reachKept, settings.duelReach());
    assertEquals(radiusKept, settings.duelRadius());
  }
}
