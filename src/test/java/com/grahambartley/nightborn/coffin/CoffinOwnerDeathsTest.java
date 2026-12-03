package com.grahambartley.nightborn.coffin;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CoffinOwnerDeathsTest {

  @ParameterizedTest(name = "sun or stake {0}, killed by another vampire {1}: freed {2}")
  @CsvSource({
    "true, true, true",
    "true, false, false",
    "false, true, false",
    "false, false, false"
  })
  @DisplayName("a coffin is freed only when another vampire ends its owner")
  void freesCoffin(final boolean sunOrStake, final boolean byVampire, final boolean freed) {
    assertEquals(freed, CoffinOwnerDeaths.freesCoffin(sunOrStake, byVampire));
  }
}
