package com.grahambartley.nightborn.blood;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.config.NightbornConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HealPaceTest {

  private static final HealPace.Paces DEFAULTS =
      HealPace.Paces.of(NightbornConfig.DEFAULTS.blood());

  @ParameterizedTest(name = "{0} blood: {1}")
  @CsvSource({"0, NONE", "7, NONE", "8, NORMAL", "9, FAST", "15, FAST", "20, FAST", "60, FAST"})
  @DisplayName("the blood a vampire holds, not its share of the bar, sets how fast it heals")
  void paceByBlood(final int blood, final HealPace pace) {
    assertEquals(pace, HealPace.of(blood, DEFAULTS));
  }

  @ParameterizedTest(name = "heal at {0}, fast at {1}, {2} blood: {3}")
  @CsvSource({"8, 15, 15, FAST", "10, 5, 9, NONE", "10, 5, 10, FAST", "1, 15, 1, NORMAL"})
  @DisplayName("a fast threshold set under the normal one never lets a vampire skip the normal")
  void thresholdsFromSettings(
      final int heal, final int fast, final int blood, final HealPace pace) {
    assertEquals(pace, HealPace.of(blood, new HealPace.Paces(heal, fast, 60, 20)));
  }

  @ParameterizedTest(name = "{0}: mends {1}")
  @CsvSource({"NONE, false", "NORMAL, true", "FAST, true"})
  @DisplayName("any pace but none mends")
  void mends(final HealPace pace, final boolean mends) {
    assertEquals(mends, pace.mends());
  }

  @ParameterizedTest(name = "{0} at healing speed {1}: every {2} ticks")
  @CsvSource({
    "NORMAL, 0.0, 60",
    "FAST, 0.0, 12",
    "NORMAL, 1.0, 30",
    "FAST, 1.0, 6",
    "NORMAL, 0.5, 40",
    "FAST, 3.0, 3",
    "NORMAL, -1.0, 60",
    "FAST, 100.0, 1"
  })
  @DisplayName("each pace heals one health on its own beat, sooner with a healing gift")
  void ticks(final HealPace pace, final double speed, final int ticks) {
    assertEquals(ticks, pace.ticks(DEFAULTS, speed));
  }

  @ParameterizedTest(name = "heal at {0}, fast at {1}: the fast pace starts at {2}")
  @CsvSource({"8, 9, 9", "8, 15, 15", "10, 5, 10", "9, 9, 9"})
  @DisplayName("the fast pace never starts below the blood a vampire needs to heal at all")
  void fastFrom(final int heal, final int fast, final int from) {
    assertEquals(from, new HealPace.Paces(heal, fast, 60, 12).fastFrom());
  }
}
