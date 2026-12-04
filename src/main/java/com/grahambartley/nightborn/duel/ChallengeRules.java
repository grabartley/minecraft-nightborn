package com.grahambartley.nightborn.duel;

import java.util.Optional;

public final class ChallengeRules {

  public enum Outcome {
    WAITING,
    MEET,
    UNANSWERED
  }

  private ChallengeRules() {}

  public static Outcome outcome(
      final Challenge challenge,
      final long night,
      final int answerNights,
      final Optional<Double> apart,
      final int reach) {
    if (challenge.offered() >= answerNights && night > challenge.lastOffered()) {
      return Outcome.UNANSWERED;
    }
    return apart.filter(distance -> distance <= reach).isPresent() ? Outcome.MEET : Outcome.WAITING;
  }

  public record Review(Challenge challenge, Outcome outcome) {}

  public static Review review(
      final Challenge challenge,
      final long night,
      final boolean challengerReady,
      final int answerNights,
      final Optional<Double> apart,
      final int reach) {
    final Outcome outcome = outcome(challenge, night, answerNights, apart, reach);
    return new Review(
        challengerReady && outcome != Outcome.UNANSWERED ? challenge.offeredOn(night) : challenge,
        outcome);
  }

  public static Optional<Boolean> defenderLosesByAbsence(
      final boolean defenderStanding, final boolean challengerStanding) {
    return defenderStanding == challengerStanding
        ? Optional.empty()
        : Optional.of(!defenderStanding);
  }

  public static long barredUntil(final long night, final int repeatNights) {
    return night + repeatNights + 1;
  }
}
