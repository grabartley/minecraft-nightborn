package com.grahambartley.nightborn.boss;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BossTargetsTest {

  @ParameterizedTest(name = "keeper {0}, its boss a foe {1}: foe {2}")
  @CsvSource({
    "true, true, true",
    "true, false, false",
    "false, true, false",
    "false, false, false"
  })
  @DisplayName("a keeper is a foe to whoever its boss is a foe to, and to nobody else")
  void keeperFoe(final boolean keeper, final boolean bossFoe, final boolean foe) {
    assertEquals(foe, BossTargets.keeperFoe(keeper, bossFoe));
  }
}
