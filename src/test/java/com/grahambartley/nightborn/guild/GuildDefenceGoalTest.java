package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GuildDefenceGoalTest {

  @ParameterizedTest(
      name = "{0} ticks since a threat, memory {1}, in follow range {2}, near home {3}: keeps {4}")
  @CsvSource({
    "0, 100, true, true, true",
    "100, 100, true, true, true",
    "101, 100, true, true, false",
    "0, 100, false, true, false",
    "0, 100, true, false, false",
    "0, 100, false, false, false",
    "20, 0, true, true, false"
  })
  @DisplayName(
      "a hunter drops a threat that stopped being one too long ago, left its follow range"
          + " or drew it away from its camp or party")
  void keeps(
      final int ticksSinceThreat,
      final int memoryTicks,
      final boolean inFollowRange,
      final boolean nearHome,
      final boolean keeps) {
    assertEquals(
        keeps, GuildDefenceGoal.keeps(ticksSinceThreat, memoryTicks, inFollowRange, nearHome));
  }
}
