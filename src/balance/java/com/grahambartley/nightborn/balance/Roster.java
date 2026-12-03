package com.grahambartley.nightborn.balance;

import java.util.Locale;
import java.util.Optional;
import java.util.OptionalInt;

public record Roster(Kind kind, Optional<String> id, boolean playerLike) {

  public enum Kind {
    VAMPIRE,
    VAMPIRE_LORD,
    HUNTER,
    VETERAN_HUNTER,
    GUILD_MASTER;

    boolean vampire() {
      return this == VAMPIRE || this == VAMPIRE_LORD;
    }
  }

  public static Roster of(final Kind kind) {
    return new Roster(kind, Optional.empty(), false);
  }

  public static Roster of(final Kind kind, final String id) {
    return new Roster(kind, Optional.of(id), false);
  }

  public static Roster player(final Kind kind, final String id) {
    return new Roster(kind, Optional.of(id), true);
  }

  public boolean vampire() {
    return kind.vampire();
  }

  public OptionalInt tier() {
    return Tier.of(id);
  }

  public String label() {
    final String label =
        id.orElse(kind == Kind.VAMPIRE || kind == Kind.HUNTER ? "mixed" : kind.name())
            .toLowerCase(Locale.ROOT);
    return playerLike ? "player " + label : label;
  }

  public String key() {
    final String label = label();
    final String plain = label.substring(label.indexOf(':') + 1);
    return playerLike ? "player-" + plain : plain;
  }
}
