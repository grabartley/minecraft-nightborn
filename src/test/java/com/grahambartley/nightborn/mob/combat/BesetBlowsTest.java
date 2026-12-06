package com.grahambartley.nightborn.mob.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BesetBlowsTest {

  @ParameterizedTest(name = "dealt by a foe {0}, beset {1}: cut {2}")
  @CsvSource({"true, 0.18, true", "false, 0.18, false", "true, 0.0, false", "false, 0.0, false"})
  @DisplayName(
      "only a foe's blow on a body that stands beset is cut, never the sun, fire or a fall")
  void blow(final boolean dealtByAFoe, final double beset, final boolean cut) {
    assertEquals(cut, BesetBlows.blow(dealtByAFoe, beset));
  }

  @ParameterizedTest(name = "fights it {0}, {1} blocks away: counts {2}")
  @CsvSource({"true, 3, true", "true, 16, true", "true, 16.1, false", "false, 3, false"})
  @DisplayName("a foe counts toward beset while it fights the body within 16 blocks")
  void besets(final boolean fightsIt, final double distance, final boolean counts) {
    assertEquals(counts, BesetBlows.besets(fightsIt, distance));
  }
}
