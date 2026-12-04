package com.grahambartley.nightborn.coffin.duel;

import com.grahambartley.nightborn.duel.ChallengeRules;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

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

  public static boolean stands(final boolean ownsCoffin, final UUID owner, final UUID challenger) {
    return ownsCoffin && !owner.equals(challenger);
  }

  public static boolean handsOver(
      final Optional<ChallengeRules.Outcome> outcome, final boolean challengerOnline) {
    return challengerOnline
        && outcome.filter(ChallengeRules.Outcome.UNANSWERED::equals).isPresent();
  }
}
