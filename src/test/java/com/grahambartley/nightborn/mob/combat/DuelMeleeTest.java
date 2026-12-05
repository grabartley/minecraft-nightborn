package com.grahambartley.nightborn.mob.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DuelMeleeTest {

  @ParameterizedTest(name = "alive {0}, in reach {1}: starts at once {2}")
  @CsvSource({
    "true, true, true",
    "true, false, false",
    "false, true, false",
    "false, false, false"
  })
  @DisplayName("a mob with its living foe in reach starts swinging at once, with no wait")
  void startsAtOnce(final boolean alive, final boolean inReach, final boolean starts) {
    assertEquals(starts, DuelMelee.startsAtOnce(alive, inReach));
  }
}
