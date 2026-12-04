package com.grahambartley.nightborn.coffin.duel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.duel.ChallengeRules;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CoffinChallengeRulesTest {

  @ParameterizedTest(name = "vampire {0}, owns coffin {1}, pending {2}, barred {3} -> {4}")
  @CsvSource({
    "true, true, false, false, DECLARED",
    "false, true, false, false, NOT_VAMPIRE",
    "true, false, false, false, NO_COFFIN",
    "true, true, true, false, PENDING",
    "true, true, false, true, BARRED",
    "false, false, true, true, NOT_VAMPIRE"
  })
  @DisplayName("only a vampire may challenge for a coffin someone owns, once at a time")
  void declare(
      final boolean vampire,
      final boolean ownsCoffin,
      final boolean pending,
      final boolean barred,
      final CoffinChallengeRules.Verdict verdict) {
    assertEquals(verdict, CoffinChallengeRules.declare(vampire, ownsCoffin, pending, barred));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "DECLARED, nightborn.coffin.challenge.declared",
    "NOT_VAMPIRE, nightborn.coffin.challenge.not_vampire",
    "NO_COFFIN, nightborn.coffin.challenge.no_coffin",
    "PENDING, nightborn.coffin.challenge.pending",
    "BARRED, nightborn.coffin.challenge.barred"
  })
  @DisplayName("each verdict names its own line")
  void key(final CoffinChallengeRules.Verdict verdict, final String key) {
    assertEquals(key, verdict.key());
  }

  @ParameterizedTest(name = "outcome {0}, challenger ready {1} -> hands over {2}")
  @CsvSource({
    "UNANSWERED, true, true",
    "UNANSWERED, false, false",
    "MEET, true, false",
    "WAITING, true, false",
    ", true, false"
  })
  @DisplayName(
      "an unanswered coffin passes over only while its challenger is there, a vampire, to take it")
  void handsOver(
      final ChallengeRules.Outcome outcome, final boolean ready, final boolean handsOver) {
    assertEquals(handsOver, CoffinChallengeRules.handsOver(Optional.ofNullable(outcome), ready));
  }
}
