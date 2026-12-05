package com.grahambartley.nightborn.mob;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VampireFoesTest {

  @ParameterizedTest(name = "keeper of a foe {0}, feud {1}: fights {2}")
  @CsvSource({"true, false, true", "false, true, true", "true, true, true", "false, false, false"})
  @DisplayName(
      "a vampire mob fights a keeper of a boss it fights, as well as anyone its feud names")
  void fights(final boolean keeperOfFoe, final boolean feud, final boolean fights) {
    assertEquals(fights, VampireFoes.fights(keeperOfFoe, feud));
  }
}
