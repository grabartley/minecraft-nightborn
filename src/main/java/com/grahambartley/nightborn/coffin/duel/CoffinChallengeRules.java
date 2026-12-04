package com.grahambartley.nightborn.coffin.duel;

import com.grahambartley.nightborn.duel.Challenge;
import com.grahambartley.nightborn.duel.ChallengeRules;
import java.util.Locale;
import java.util.Optional;

public final class CoffinChallengeRules {

  public enum Verdict {
    DECLARED,
    NOT_VAMPIRE,
    NO_COFFIN,
    PENDING,
    BARRED;

    public String key() {
      return "nightborn.coffin.challenge." + name().toLowerCase(Locale.ROOT);
    }
  }

  private CoffinChallengeRules() {}

  public static Verdict declare(
      final boolean challengerVampire,
      final boolean ownsCoffin,
      final boolean pending,
      final boolean barred) {
    if (!challengerVampire) {
      return Verdict.NOT_VAMPIRE;
    }
    if (!ownsCoffin) {
      return Verdict.NO_COFFIN;
    }
    if (pending) {
      return Verdict.PENDING;
    }
    return barred ? Verdict.BARRED : Verdict.DECLARED;
  }

  public static boolean lapses(
      final boolean ownsCoffin,
      final Challenge challenge,
      final long night,
      final int answerNights) {
    return !ownsCoffin
        || challenge.offered() < answerNights && night > challenge.lastOffered() + answerNights;
  }

  public static boolean handsOver(
      final Optional<ChallengeRules.Outcome> outcome, final boolean challengerReady) {
    return challengerReady && outcome.filter(ChallengeRules.Outcome.UNANSWERED::equals).isPresent();
  }
}
