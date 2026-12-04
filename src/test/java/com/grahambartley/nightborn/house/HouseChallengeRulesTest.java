package com.grahambartley.nightborn.house;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HouseChallengeRulesTest {

  @ParameterizedTest(name = "member {0}, stage {1} vs {2}, pending {3}, barred {4} -> {5}")
  @CsvSource({
    "true, 2, 2, false, false, DECLARED",
    "true, 3, 2, false, false, DECLARED",
    "true, 1, 2, false, false, TOO_YOUNG",
    "false, 3, 2, false, false, NOT_MEMBER",
    "true, 2, 2, true, false, PENDING",
    "true, 2, 2, false, true, BARRED"
  })
  @DisplayName("only a member of the lord's stage or older may challenge, once at a time")
  void declare(
      final boolean member,
      final int stage,
      final int lordStage,
      final boolean pending,
      final boolean barred,
      final HouseChallengeRules.Verdict verdict) {
    assertEquals(verdict, HouseChallengeRules.declare(member, stage, lordStage, pending, barred));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "DECLARED, nightborn.house.challenge.declared",
    "TOO_YOUNG, nightborn.house.challenge.too_young"
  })
  @DisplayName("each verdict names its own line")
  void key(final HouseChallengeRules.Verdict verdict, final String key) {
    assertEquals(key, verdict.key());
  }

  @ParameterizedTest(name = "pending {0}, operator {1} -> {2}")
  @CsvSource({"false, false, true", "true, false, false", "true, true, true", "false, true, true"})
  @DisplayName("a lord cannot disband a challenged house, but an operator can")
  void mayDisband(final boolean pending, final boolean operator, final boolean may) {
    assertEquals(may, HouseChallengeRules.mayDisband(pending, operator));
  }
}
