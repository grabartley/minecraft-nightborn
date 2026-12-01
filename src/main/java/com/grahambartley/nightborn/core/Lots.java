package com.grahambartley.nightborn.core;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class Lots {

  private Lots() {}

  public static Optional<UUID> drawn(final Collection<UUID> among, final long round) {
    return among.stream().min(Comparator.comparingLong(member -> lot(member, round)));
  }

  public static List<UUID> order(final Collection<UUID> among, final long round) {
    return among.stream().sorted(Comparator.comparingLong(member -> lot(member, round))).toList();
  }

  static long lot(final UUID member, final long round) {
    long mixed = member.getMostSignificantBits() ^ member.getLeastSignificantBits() ^ round;
    mixed = (mixed ^ (mixed >>> 33)) * 0xff51afd7ed558ccdL;
    mixed = (mixed ^ (mixed >>> 33)) * 0xc4ceb9fe1a85ec53L;
    return mixed ^ (mixed >>> 33);
  }
}
