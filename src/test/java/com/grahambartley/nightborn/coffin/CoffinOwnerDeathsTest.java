package com.grahambartley.nightborn.coffin;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CoffinOwnerDeathsTest {

  @ParameterizedTest(name = "killed by a vampire {0}, by their own hand {1}: freed {2}")
  @CsvSource({
    "true, false, true",
    "true, true, false",
    "false, false, false",
    "false, true, false"
  })
  @DisplayName("a coffin is freed only when another vampire kills its owner")
  void freesCoffin(final boolean byVampire, final boolean ownHand, final boolean freed) {
    assertEquals(freed, CoffinOwnerDeaths.freesCoffin(byVampire, ownHand));
  }
}
