package com.grahambartley.nightborn.feeding;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class VictimHolders {

  public record Holder(
      UUID vampire, long started, float gripPerTick, double victimStruggle, boolean finisher) {}

  private VictimHolders() {}

  public static Optional<Holder> lead(final List<Holder> holders) {
    return holders.stream()
        .min(Comparator.comparingLong(Holder::started).thenComparing(Holder::vampire));
  }

  public static float gripPerTick(final List<Holder> holders) {
    return (float)
        Math.min(1.0, holders.stream().mapToDouble(holder -> holder.gripPerTick()).sum());
  }

  public static double victimStruggle(final List<Holder> holders) {
    return holders.stream().mapToDouble(Holder::victimStruggle).min().orElse(1.0);
  }

  public static boolean finisher(final List<Holder> holders) {
    return holders.stream().anyMatch(Holder::finisher);
  }
}
