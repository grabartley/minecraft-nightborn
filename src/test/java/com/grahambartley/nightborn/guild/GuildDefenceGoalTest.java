package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GuildDefenceGoalTest {

  @ParameterizedTest(
      name = "{0} ticks since a threat of {1}, unseen {2} of {3}, within reach {4}: keeps {5}")
  @CsvSource({
    "0, 100, 0, 60, true, true",
    "100, 100, 0, 60, true, true",
    "101, 100, 0, 60, true, false",
    "0, 100, 60, 60, true, true",
    "0, 100, 61, 60, true, false",
    "0, 100, 0, 60, false, false",
    "20, 0, 0, 60, true, false"
  })
  @DisplayName(
      "a hunter drops a threat that stopped being one too long ago, that it lost sight of,"
          + " or that left its reach, its camp or party, or joined its team")
  void keeps(
      final int ticksSinceThreat,
      final int memoryTicks,
      final int ticksUnseen,
      final int mostUnseen,
      final boolean withinReach,
      final boolean keeps) {
    assertEquals(
        keeps,
        GuildDefenceGoal.keeps(
            ticksSinceThreat, memoryTicks, ticksUnseen, mostUnseen, withinReach));
  }
}
