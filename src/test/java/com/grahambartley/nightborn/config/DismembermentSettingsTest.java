package com.grahambartley.nightborn.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class DismembermentSettingsTest {

  static Stream<Setting<?>> settings() {
    return DismembermentSettings.SETTINGS.stream();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("settings")
  @DisplayName("every setting in the section belongs to it and reads its default")
  void ownsItsSettings(final Setting<?> setting) {
    assertEquals(DismembermentSettings.SECTION, setting.section());
    assertEquals(setting.defaultValue(), setting.get(NightbornConfig.DEFAULTS));
  }

  @ParameterizedTest(name = "{0}/{1}/{2}/{3} kept as {4}/{5}/{6}/{7}")
  @CsvSource({
    "25, 20, 50, 35, 25, 20, 50, 35",
    "-5, 0, 0, -1, 0, 1, 1, 0",
    "150, 200, 101, 120, 100, 100, 100, 100"
  })
  @DisplayName("the constructor clamps every share to its bounds")
  void clamps(
      final int chance,
      final int strong,
      final int massive,
      final int hurt,
      final int keptChance,
      final int keptStrong,
      final int keptMassive,
      final int keptHurt) {
    final DismembermentSettings settings =
        new DismembermentSettings(
            true, true, chance, strong, massive, hurt, 60, 20, 3, 20, 10, 200, 8, 32);
    assertEquals(keptChance, settings.severChance());
    assertEquals(keptStrong, settings.strongBlow());
    assertEquals(keptMassive, settings.massiveBlow());
    assertEquals(keptHurt, settings.badlyHurt());
  }

  @ParameterizedTest(name = "human {0}s, vampire {1}s, pulse {2}s kept as {3}/{4}/{5}")
  @CsvSource({"60, 20, 3, 60, 20, 3", "-1, -1, 0, 0, 0, 1", "900, 700, 99, 600, 600, 60"})
  @DisplayName("the constructor clamps every bleed time to its bounds")
  void clampsBleeds(
      final int human,
      final int vampire,
      final int pulse,
      final int keptHuman,
      final int keptVampire,
      final int keptPulse) {
    final DismembermentSettings settings =
        new DismembermentSettings(
            true, true, 15, 15, 50, 35, human, vampire, pulse, 20, 10, 200, 8, 32);
    assertEquals(keptHuman, settings.humanBleedSeconds());
    assertEquals(keptVampire, settings.vampireBleedSeconds());
    assertEquals(keptPulse, settings.bleedPulseSeconds());
  }

  @ParameterizedTest(name = "regrow {0} minutes, drain {1}% kept as {2}/{3}")
  @CsvSource({"20, 10, 20, 10", "0, -5, 1, 0", "999, 150, 240, 100"})
  @DisplayName("the constructor clamps the regrow time and the drain share to their bounds")
  void clampsRegrowth(
      final int minutes, final int drain, final int keptMinutes, final int keptDrain) {
    final DismembermentSettings settings =
        new DismembermentSettings(
            true, true, 15, 15, 50, 35, 60, 20, 3, minutes, drain, 200, 8, 32);
    assertEquals(keptMinutes, settings.vampireRegrowMinutes());
    assertEquals(keptDrain, settings.drainRegrowPercent());
  }

  @ParameterizedTest(name = "downed {0}%, hearing {1}, voice {2} kept as {3}/{4}/{5}")
  @CsvSource({"200, 8, 32, 200, 8, 32", "50, 0, 0, 100, 1, 1", "5000, 99, 500, 1000, 32, 128"})
  @DisplayName("the constructor clamps the beheaded downed time, the headless hearing and voice")
  void clampsBeheading(
      final int downed,
      final int hearing,
      final int voice,
      final int keptDowned,
      final int keptHearing,
      final int keptVoice) {
    final DismembermentSettings settings =
        new DismembermentSettings(
            true, true, 15, 15, 50, 35, 60, 20, 3, 20, 10, downed, hearing, voice);
    assertEquals(keptDowned, settings.beheadedDownedPercent());
    assertEquals(keptHearing, settings.headlessHearing());
    assertEquals(keptVoice, settings.headlessVoiceRange());
  }
}
