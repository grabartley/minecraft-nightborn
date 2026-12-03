package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GuildDefenceGoalTest {

  @ParameterizedTest(
      name = "hostile {0}, left alone {1}, attacks a member {2}, of the guild {3}: defends {4}")
  @CsvSource({
    "true, true, true, true, false",
    "true, true, true, false, false",
    "true, true, false, true, false",
    "true, true, false, false, false",
    "true, false, true, true, false",
    "true, false, true, false, true",
    "true, false, false, true, false",
    "true, false, false, false, false",
    "false, true, true, true, false",
    "false, true, true, false, false",
    "false, true, false, true, false",
    "false, true, false, false, false",
    "false, false, true, true, false",
    "false, false, true, false, false",
    "false, false, false, true, false",
    "false, false, false, false, false"
  })
  void defendsAMemberFromAHostileMobThatIsNotLeftAloneOrOfTheGuild(
      final boolean hostile,
      final boolean leftAlone,
      final boolean attacksMember,
      final boolean guild,
      final boolean defends) {
    assertEquals(defends, GuildDefenceGoal.defends(hostile, leftAlone, attacksMember, guild));
  }
}
