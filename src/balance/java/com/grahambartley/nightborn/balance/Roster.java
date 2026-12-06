package com.grahambartley.nightborn.balance;

import java.util.Locale;
import java.util.Optional;
import java.util.OptionalInt;

public record Roster(Kind kind, Optional<String> id, boolean playerLike, int count, boolean led) {

  public enum Kind {
    VAMPIRE,
    VAMPIRE_LORD,
    HUNTER,
    RAID_LEADER,
    GUILD_MASTER;

    boolean vampire() {
      return this == VAMPIRE || this == VAMPIRE_LORD;
    }
  }

  public static Roster of(final Kind kind) {
    return new Roster(kind, Optional.empty(), false, 0, false);
  }

  public static Roster of(final Kind kind, final String id) {
    return new Roster(kind, Optional.of(id), false, 0, false);
  }

  public static Roster player(final Kind kind, final String id) {
    return new Roster(kind, Optional.of(id), true, 0, false);
  }

  public static Roster ledBy(final Kind kind, final String id, final int count) {
    return new Roster(kind, Optional.of(id), false, count, true);
  }

  public boolean vampire() {
    return kind.vampire();
  }

  public OptionalInt tier() {
    return led ? OptionalInt.empty() : Tier.of(id);
  }

  public int size(final int matchupSize) {
    return count > 0 ? count : matchupSize;
  }

  public Roster at(final int slot) {
    return led && slot == 0 ? of(Kind.RAID_LEADER) : this;
  }

  public String label() {
    final String label =
        id.orElse(kind == Kind.VAMPIRE || kind == Kind.HUNTER ? "mixed" : kind.name())
            .toLowerCase(Locale.ROOT);
    final String party = led ? "raid_leader and " + (count - 1) + " " + label : label;
    return playerLike ? "player " + party : party;
  }

  public String key() {
    final String plain = plain();
    final String party = led ? "raid_leader+" + (count - 1) + "_" + plain : plain;
    return playerLike ? "player-" + party : party;
  }

  private String plain() {
    final String label =
        id.orElse(kind == Kind.VAMPIRE || kind == Kind.HUNTER ? "mixed" : kind.name())
            .toLowerCase(Locale.ROOT);
    return label.substring(label.indexOf(':') + 1);
  }
}
