package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GuildDefenceGoalTest {

  @ParameterizedTest(name = "hostile {0}, attacks a member {1}, of the guild {2}: defends {3}")
  @CsvSource({
    "true, true, false, true",
    "true, false, false, false",
    "false, true, false, false",
    "false, false, false, false",
    "true, true, true, false",
    "false, true, true, false",
    "true, false, true, false",
    "false, false, true, false"
  })
  void defendsAMemberFromAHostileMobThatIsNotOfTheGuild(
      final boolean hostile,
      final boolean attacksMember,
      final boolean guild,
      final boolean defends) {
    assertEquals(defends, GuildDefenceGoal.defends(hostile, attacksMember, guild));
  }
}
