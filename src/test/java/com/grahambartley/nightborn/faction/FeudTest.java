package com.grahambartley.nightborn.faction;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FeudTest {

  @ParameterizedTest(name = "vampire {0}, player {1}, guild mob {2} -> {3}")
  @CsvSource({
    "true, true, false, VAMPIRES",
    "true, false, false, VAMPIRES",
    "true, false, true, VAMPIRES",
    "false, true, false, HUNTERS",
    "false, false, true, HUNTERS",
    "false, false, false, NONE"
  })
  @DisplayName(
      "a vampire is on the vampires' side, a human player or guild mob on the hunters', anyone"
          + " else on neither")
  void sides(
      final boolean vampire, final boolean player, final boolean guildMob, final Feud.Side side) {
    assertEquals(side, Feud.side(vampire, player, guildMob));
  }
}
