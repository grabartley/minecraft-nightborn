package com.grahambartley.nightborn.boss;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class UntouchableSwitchTest {

  @ParameterizedTest(
      name =
          "busy {0}, on boss {1}, hurtable {2}, on keeper {3}, target live {4}, keeper {5},"
              + " other {6}: {7}")
  @CsvSource({
    "false, true, true, false, false, true, true, STAY",
    "false, true, false, false, false, true, true, KEEPER",
    "false, true, false, false, false, true, false, KEEPER",
    "false, true, false, false, false, false, true, OTHER",
    "false, true, false, false, false, false, false, STAY",
    "true, true, false, false, false, true, true, STAY",
    "true, false, true, true, true, false, false, STAY",
    "false, false, true, true, true, true, false, BOSS",
    "false, false, true, false, true, false, true, BOSS",
    "false, false, true, false, false, false, false, BOSS",
    "false, false, false, true, true, true, false, STAY",
    "false, false, false, false, true, true, true, KEEPER",
    "false, false, false, false, true, false, true, STAY",
    "false, false, false, true, false, true, false, KEEPER",
    "false, false, false, false, false, false, true, OTHER",
    "false, false, false, false, false, false, false, BOSS"
  })
  @DisplayName(
      "an NPC on a boss that cannot be hurt turns to the nearest keeper, then another foe, and"
          + " back to the boss once it can be hurt, never while busy")
  void turn(
      final boolean busy,
      final boolean onBoss,
      final boolean hurtable,
      final boolean onKeeper,
      final boolean targetLive,
      final boolean keeperLeft,
      final boolean otherLeft,
      final UntouchableSwitch.Turn turn) {
    assertEquals(
        turn,
        UntouchableSwitch.turn(
            busy, onBoss, hurtable, onKeeper, targetLive, keeperLeft, otherLeft));
  }
}
