package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RoundRuleTest {

  @ParameterizedTest(
      name = "{0} vampires alive, {1} standing, {2} hunters alive, fallen {3} at tick {4}: {5}")
  @CsvSource({
    "3, 3, 2, 0, 10, ONGOING",
    "0, 0, 2, 0, 10, HUNTERS",
    "2, 2, 0, 0, 10, VAMPIRES",
    "0, 0, 0, 0, 10, DRAW",
    "1, 0, 1, 199, 10, ONGOING",
    "1, 0, 1, 200, 10, HUNTERS",
    "1, 0, 0, 200, 10, DRAW",
    "1, 1, 1, 0, 3599, ONGOING",
    "1, 1, 1, 0, 3600, DRAW",
    "0, 0, 1, 0, 3600, HUNTERS"
  })
  void judge(
      final int vampiresAlive,
      final int vampiresStanding,
      final int huntersAlive,
      final int fallen,
      final int ticks,
      final RoundRule.Verdict want) {
    assertEquals(
        want,
        RoundRule.judge(
            new RoundRule.Count(vampiresAlive, vampiresStanding, huntersAlive), fallen, ticks));
  }

  @ParameterizedTest(name = "a downed vampire that rises after {0} ticks keeps the round going")
  @CsvSource({"20", "100", "199"})
  void aVampireThatRisesFightsOn(final int downTicks) {
    int fallen = 0;
    for (int tick = 1; tick <= downTicks; tick++) {
      fallen = RoundRule.fallenTicks(fallen, 0);
      assertEquals(
          RoundRule.Verdict.ONGOING, RoundRule.judge(new RoundRule.Count(1, 0, 1), fallen, tick));
    }
    fallen = RoundRule.fallenTicks(fallen, 1);
    assertEquals(0, fallen);
    assertEquals(
        RoundRule.Verdict.ONGOING,
        RoundRule.judge(new RoundRule.Count(1, 1, 1), fallen, downTicks + 1));
  }

  @ParameterizedTest(name = "{0} fallen ticks then {1} standing gives {2}")
  @CsvSource({"0, 0, 1", "5, 0, 6", "5, 1, 0", "199, 2, 0"})
  void fallenTicks(final int before, final int standing, final int after) {
    assertEquals(after, RoundRule.fallenTicks(before, standing));
  }

  @ParameterizedTest(name = "{0} is over {1} and won by {2}")
  @CsvSource({
    "ONGOING, false, ''",
    "VAMPIRES, true, VAMPIRES",
    "HUNTERS, true, HUNTERS",
    "DRAW, true, ''"
  })
  void verdict(final RoundRule.Verdict verdict, final boolean over, final String winner) {
    assertEquals(over, verdict.over());
    assertEquals(winner, verdict.winner().map(Side::name).orElse(""));
  }
}
