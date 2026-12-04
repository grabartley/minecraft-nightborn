package com.grahambartley.nightborn.duel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ChallengeRulesTest {

  static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-000000000001");

  @ParameterizedTest(name = "offered {0} nights, last {1}, now {2}, apart {3} -> {4}")
  @CsvSource({
    "0, 10, 10, , WAITING",
    "2, 12, 13, , WAITING",
    "3, 13, 13, , WAITING",
    "3, 13, 14, , UNANSWERED",
    "3, 13, 30, 2.0, UNANSWERED",
    "0, 10, 30, , WAITING",
    "1, 11, 11, 5.9, MEET",
    "1, 11, 11, 6.0, MEET",
    "1, 11, 11, 6.1, WAITING"
  })
  @DisplayName("a defender loses only after three whole nights the challenger could be met on")
  void outcome(
      final int offered,
      final long lastOffered,
      final long night,
      final Double apart,
      final ChallengeRules.Outcome outcome) {
    assertEquals(
        outcome,
        ChallengeRules.outcome(
            new Challenge(PLAYER, 10L, offered, lastOffered),
            night,
            3,
            Optional.ofNullable(apart),
            6));
  }

  @ParameterizedTest(name = "defender standing {0}, challenger standing {1} -> defender loses {2}")
  @CsvSource({"true, true,", "false, false,", "false, true, true", "true, false, false"})
  @DisplayName("a fighter who leaves the circle loses, and if both leave nobody does")
  void absence(final boolean defender, final boolean challenger, final Boolean defenderLoses) {
    assertEquals(
        Optional.ofNullable(defenderLoses),
        ChallengeRules.defenderLosesByAbsence(defender, challenger));
  }

  @ParameterizedTest(name = "lost on night {0} with {1} nights -> barred until {2}")
  @CsvSource({"10, 7, 18", "0, 0, 1"})
  @DisplayName("a lost challenge cannot be made again until the nights have passed")
  void barredUntil(final long night, final int repeat, final long until) {
    assertEquals(until, ChallengeRules.barredUntil(night, repeat));
  }

  @ParameterizedTest(name = "challenger online on nights {0} -> lost on night {1}")
  @CsvSource({
    "11 12 13 14 15, 14",
    "11 12 13, 14",
    "11 13 15 16, 16",
    "12 12 12 13, -1",
    "10 11, -1"
  })
  @DisplayName(
      "reviewed night by night, the defender loses once the challenger has been there three whole nights")
  void reviewsNightByNight(final String online, final long lostOn) {
    final Set<Long> present =
        Arrays.stream(online.split(" ")).map(Long::parseLong).collect(Collectors.toSet());
    Challenge challenge = Challenge.declared(PLAYER, 10L);
    long lost = -1L;
    for (long night = 10L; night <= 20L && lost < 0; night++) {
      for (int review = 0; review < 3 && lost < 0; review++) {
        final ChallengeRules.Review step =
            ChallengeRules.review(
                challenge, night, present.contains(night), 3, Optional.empty(), 6);
        challenge = step.challenge();
        if (step.outcome() == ChallengeRules.Outcome.UNANSWERED) {
          lost = night;
        }
      }
    }
    assertEquals(lostOn, lost);
  }
}
