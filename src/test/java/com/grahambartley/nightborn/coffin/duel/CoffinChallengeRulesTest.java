package com.grahambartley.nightborn.coffin.duel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.duel.Challenge;
import com.grahambartley.nightborn.duel.ChallengeRules;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CoffinChallengeRulesTest {

  static final UUID CHALLENGER = UUID.fromString("00000000-0000-0000-0000-000000000002");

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

  @ParameterizedTest(
      name = "owns coffin {0}, offered {1} nights, last met night {2}, now {3} -> lapses {4}")
  @CsvSource({
    "true, 0, 10, 10, false",
    "true, 1, 10, 13, false",
    "true, 2, 10, 14, true",
    "true, 2, 12, 14, false",
    "true, 3, 10, 30, false",
    "false, 3, 10, 10, true"
  })
  @DisplayName(
      "a challenge lapses once the coffin is gone, or its challenger stays away three nights before it is won")
  void lapses(
      final boolean ownsCoffin,
      final int offered,
      final long lastMet,
      final long night,
      final boolean lapses) {
    assertEquals(
        lapses,
        CoffinChallengeRules.lapses(
            ownsCoffin, new Challenge(CHALLENGER, 10L, offered, lastMet), night, 3));
  }
}
