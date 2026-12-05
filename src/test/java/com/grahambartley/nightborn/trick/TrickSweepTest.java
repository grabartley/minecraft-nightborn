package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TrickSweepTest {

  @ParameterizedTest(name = "base {0}, ratio {1}: {2}")
  @CsvSource({"7.0, 0.0, 1.0", "7.0, 0.5, 4.5", "2.0, 0.75, 2.5"})
  @DisplayName("a sweep deals one, plus Sweeping's share of the blow")
  void damage(final float base, final double ratio, final float dealt) {
    assertEquals(dealt, TrickSweep.damage(base, ratio), 1.0E-5F);
  }

  @ParameterizedTest(name = "struck {0}, attacker {1}, ally {2}, marker {3}: {4}")
  @CsvSource({
    "false, false, false, false, true",
    "true, false, false, false, false",
    "false, true, false, false, false",
    "false, false, true, false, false",
    "false, false, false, true, false"
  })
  @DisplayName("a sweep spares the one struck, the striker, allies and markers")
  void swept(
      final boolean struck,
      final boolean attacker,
      final boolean ally,
      final boolean marker,
      final boolean swept) {
    assertEquals(swept, TrickSweep.swept(struck, attacker, ally, marker));
  }

  @ParameterizedTest(name = "teammate {0}, hunter mob {1}, its foe {2}: spared {3}")
  @CsvSource({
    "false, false, false, false",
    "true, false, false, true",
    "false, true, true, false",
    "false, true, false, true",
    "true, true, true, true"
  })
  @DisplayName("a player's sweep spares teammates, and a hunter mob's spares all but its foes")
  void spared(
      final boolean teammate, final boolean guild, final boolean foe, final boolean spared) {
    assertEquals(spared, TrickSweep.spared(teammate, guild, foe));
  }
}
