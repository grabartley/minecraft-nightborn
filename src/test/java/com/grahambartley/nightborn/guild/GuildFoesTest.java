package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GuildFoesTest {

  @ParameterizedTest(name = "struck or fighting {0}, guild mob {1}, sworn hunter {2} -> {3}")
  @CsvSource({
    "true, false, false, true",
    "false, false, false, false",
    "true, true, false, false",
    "true, false, true, false",
    "true, true, true, false",
    "false, false, true, false"
  })
  @DisplayName("the guild fights back against anyone but its own, sworn hunters included")
  void answersBlow(
      final boolean struck, final boolean guildMob, final boolean sworn, final boolean expected) {
    assertEquals(expected, GuildFoes.answersBlow(struck, guildMob, sworn));
  }
}
