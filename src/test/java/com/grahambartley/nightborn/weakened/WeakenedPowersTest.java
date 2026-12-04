package com.grahambartley.nightborn.weakened;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.blood.Starvation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WeakenedPowersTest {

  private static final int STOP_AT = 50;

  @ParameterizedTest(name = "crucifix {0} + holy water {1}: stopped {2}")
  @CsvSource({
    "0, 0, false",
    "40, 0, false",
    "0, 40, false",
    "49, 0, false",
    "50, 0, true",
    "52, 0, true",
    "40, 40, true",
    "100, 0, true"
  })
  @DisplayName("powers stop only once the total weakening reaches the threshold")
  void threshold(final int crucifix, final int holyWater, final boolean stopped) {
    final WeakenedSources sources =
        WeakenedSources.NONE.with("crucifix", crucifix, 20).with("holy_water", holyWater, 20);
    assertEquals(stopped, WeakenedPowers.stopped(sources, false, STOP_AT));
  }

  @ParameterizedTest(name = "starving {0}: stopped {1}")
  @CsvSource({"0, false", "1, true", "30, true"})
  @DisplayName("any starving still stops powers, as it always has")
  void starving(final int strength, final boolean stopped) {
    assertEquals(
        stopped,
        WeakenedPowers.stopped(
            WeakenedSources.NONE.with(Starvation.SOURCE, strength, 20), false, STOP_AT));
  }

  @ParameterizedTest(name = "at the cap {0}: stopped {1}")
  @CsvSource({"true, true", "false, false"})
  @DisplayName("a downed vampire is at the cap and has no powers")
  void atCap(final boolean atCap, final boolean stopped) {
    assertEquals(stopped, WeakenedPowers.stopped(WeakenedSources.NONE, atCap, STOP_AT));
  }

  @ParameterizedTest(name = "stop at {0}, weakened {1}: stopped {2}")
  @CsvSource({"1, 1, true", "1, 0, false", "100, 99, false", "100, 100, true"})
  @DisplayName("the threshold follows the setting")
  void followsTheSetting(final int stopAt, final int weakened, final boolean stopped) {
    assertEquals(
        stopped,
        WeakenedPowers.stopped(WeakenedSources.NONE.with("crucifix", weakened, 20), false, stopAt));
  }
}
