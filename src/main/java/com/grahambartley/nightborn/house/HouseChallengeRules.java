package com.grahambartley.nightborn.house;

import java.util.Locale;

public final class HouseChallengeRules {

  public enum Verdict {
    DECLARED,
    NOT_MEMBER,
    TOO_YOUNG,
    PENDING,
    BARRED;

    public String key() {
      return "nightborn.house.challenge." + name().toLowerCase(Locale.ROOT);
    }
  }

  private HouseChallengeRules() {}

  public static Verdict declare(
      final boolean member,
      final int challengerStage,
      final int lordStage,
      final boolean pending,
      final boolean barred) {
    if (!member) {
      return Verdict.NOT_MEMBER;
    }
    if (challengerStage < lordStage) {
      return Verdict.TOO_YOUNG;
    }
    if (pending) {
      return Verdict.PENDING;
    }
    return barred ? Verdict.BARRED : Verdict.DECLARED;
  }

  public static boolean mayDisband(final boolean pendingChallenge, final boolean operator) {
    return operator || !pendingChallenge;
  }
}
