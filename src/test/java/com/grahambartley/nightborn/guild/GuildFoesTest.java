package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GuildFoesTest {

  @ParameterizedTest(name = "guild mob {0}, sworn hunter {1} -> {2}")
  @CsvSource({"true, false, true", "false, true, true", "true, true, true", "false, false, false"})
  @DisplayName("the guild counts its own mobs and every sworn hunter as one of its own")
  void member(final boolean guildMob, final boolean sworn, final boolean expected) {
    assertEquals(expected, GuildFoes.member(guildMob, sworn));
  }
}
