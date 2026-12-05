package com.grahambartley.nightborn.boss;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class UntouchableSwitchTest {

  @ParameterizedTest(
      name = "busy {0}, on boss {1}, hurtable {2}, on another foe {3}, keeper {4}, other {5}: {6}")
  @CsvSource({
    "false, true, true, false, true, true, STAY",
    "false, true, false, false, true, true, KEEPER",
    "false, true, false, false, true, false, KEEPER",
    "false, true, false, false, false, true, OTHER",
    "false, true, false, false, false, false, STAY",
    "true, true, false, false, true, true, STAY",
    "true, false, true, true, false, false, STAY",
    "false, false, true, true, true, false, BOSS",
    "false, false, true, true, false, true, BOSS",
    "false, false, true, false, false, false, BOSS",
    "false, false, false, true, true, false, STAY",
    "false, false, false, true, true, true, STAY",
    "false, false, false, true, false, true, STAY",
    "false, false, false, false, true, false, KEEPER",
    "false, false, false, false, false, true, OTHER",
    "false, false, false, false, false, false, BOSS"
  })
  @DisplayName(
      "an NPC on a boss that cannot be hurt turns to the nearest keeper, then another foe, and"
          + " back to the boss once it can be hurt, never while busy or off another live foe")
  void turn(
      final boolean busy,
      final boolean onBoss,
      final boolean hurtable,
      final boolean onOtherFoe,
      final boolean keeperLeft,
      final boolean otherLeft,
      final UntouchableSwitch.Turn turn) {
    assertEquals(
        turn,
        UntouchableSwitch.turn(
            new UntouchableSwitch.Situation(
                busy, onBoss, hurtable, onOtherFoe, keeperLeft, otherLeft)));
  }

  @ParameterizedTest(
      name =
          "boss alive {0}, on boss {1}, switched {2}, on chosen {3}, on keeper {4}, on arena foe"
              + " {5}, no target {6}: keeps {7}")
  @CsvSource({
    "true, true, false, false, false, true, false, true",
    "true, true, true, false, false, true, false, true",
    "false, true, false, false, false, true, false, false",
    "false, false, true, true, false, true, false, false",
    "true, false, true, true, false, true, false, true",
    "true, false, true, false, true, true, false, true",
    "true, false, true, false, false, true, false, true",
    "true, false, true, false, false, false, true, true",
    "true, false, false, false, false, false, true, false",
    "true, false, false, false, true, true, false, false",
    "true, false, true, false, false, false, false, false"
  })
  @DisplayName(
      "an NPC remembers the boss only while it is on it or, once switched off it, on a foe in the"
          + " fight, so a lost target never pulls it back to a boss it was not switched off")
  void keepsBoss(
      final boolean bossAlive,
      final boolean onBoss,
      final boolean switched,
      final boolean onChosen,
      final boolean onKeeper,
      final boolean onArenaFoe,
      final boolean noTarget,
      final boolean keeps) {
    assertEquals(
        keeps,
        UntouchableSwitch.keepsBoss(
            bossAlive, onBoss, switched, onChosen, onKeeper, onArenaFoe, noTarget));
  }

  @ParameterizedTest(name = "busy {0}, pace {1}: check again in {2}")
  @CsvSource({"false, 10, 10", "true, 10, 1", "false, 20, 20", "true, 20, 1"})
  @DisplayName("an NPC busy when it checks looks again next tick, so it switches as its swing ends")
  void recheckTicks(final boolean busy, final int pace, final int ticks) {
    assertEquals(ticks, UntouchableSwitch.recheckTicks(busy, pace));
  }
}
