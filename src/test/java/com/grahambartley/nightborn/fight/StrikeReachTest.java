package com.grahambartley.nightborn.fight;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StrikeReachTest {

  @ParameterizedTest(name = "vampire {0}, guild {1} -> {2}")
  @CsvSource({"true, false, true", "false, true, true", "true, true, true", "false, false, false"})
  @DisplayName("vampires and hunters strike by a player's reach, other mobs keep their own")
  void duellist(final boolean vampire, final boolean guild, final boolean want) {
    assertEquals(want, StrikeReach.duellist(vampire, guild));
  }

  @ParameterizedTest(name = "base {0}, limb share {1} -> {2}")
  @CsvSource({"3.0, 0.0, 3.0", "3.0, -0.25, 2.25", "3.0, -0.5, 1.5", "3.0, -1.0, 0.0"})
  @DisplayName("a lost limb shortens a mob's reach by the share it takes from a player's")
  void reach(final double base, final float limbReach, final double want) {
    assertEquals(want, StrikeReach.reach(base, limbReach), 0.0001);
  }

  @ParameterizedTest(name = "squared distance {0}, reach {1} -> {2}")
  @CsvSource({
    "0.0, 3.0, true",
    "4.0, 3.0, true",
    "8.99, 3.0, true",
    "9.0, 3.0, false",
    "16.0, 3.0, false",
    "0.0, 0.0, false"
  })
  @DisplayName(
      "a target is struck when its body is nearer the eyes than the reach, as for a player")
  void within(final double squaredDistance, final double reach, final boolean want) {
    assertEquals(want, StrikeReach.within(squaredDistance, reach));
  }
}
