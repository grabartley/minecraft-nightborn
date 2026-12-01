package com.grahambartley.nightborn.raid;

import com.grahambartley.nightborn.core.Lots;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public final class DayWatch {

  private DayWatch() {}

  public static boolean watchDay(final long day, final long house, final int every) {
    return every > 0 && Math.floorMod(day + Long.hashCode(house), every) == 0;
  }

  public static Optional<UUID> watcher(
      final Collection<UUID> living, final long day, final Optional<UUID> excused) {
    return Lots.drawn(
        living.stream().filter(member -> !excused.equals(Optional.of(member))).toList(), day);
  }
}
