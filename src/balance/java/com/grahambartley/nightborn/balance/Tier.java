package com.grahambartley.nightborn.balance;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

public final class Tier {

  public static final List<String> STAGES =
      List.of("nightborn:fledgling", "nightborn:adult", "nightborn:elder", "nightborn:ancient");
  public static final List<String> RANKS =
      List.of("nightborn:initiate", "nightborn:hunter", "nightborn:veteran", "nightborn:master");

  private Tier() {}

  public static OptionalInt of(final Optional<String> id) {
    if (id.isEmpty()) {
      return OptionalInt.empty();
    }
    final int stage = STAGES.indexOf(id.get());
    if (stage >= 0) {
      return OptionalInt.of(stage);
    }
    final int rank = RANKS.indexOf(id.get());
    return rank >= 0 ? OptionalInt.of(rank) : OptionalInt.empty();
  }

  public static String stage(final int tier) {
    return STAGES.get(tier);
  }

  public static String rank(final int tier) {
    return RANKS.get(tier);
  }

  public static String name(final String id) {
    return id.substring(id.indexOf(':') + 1);
  }
}
