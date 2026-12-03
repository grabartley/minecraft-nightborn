package com.grahambartley.nightborn.balance;

import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;

public record RoundResult(
    String matchup,
    Optional<Side> winner,
    int ticks,
    Map<Side, Tally.Blows> blows,
    Map<Side, Set<String>> tags,
    DownLog.Summary downs,
    Map<Side, SideStats> stats,
    OptionalDouble winnerHealth) {

  public RoundResult(
      final String matchup,
      final Optional<Side> winner,
      final int ticks,
      final Map<Side, Tally.Blows> blows,
      final Map<Side, Set<String>> tags) {
    this(
        matchup,
        winner,
        ticks,
        blows,
        tags,
        DownLog.Summary.NONE,
        Map.of(),
        OptionalDouble.empty());
  }

  public Tally.Blows blowsOf(final Side side) {
    return blows.getOrDefault(side, Tally.Blows.NONE);
  }

  public Set<String> tagsOf(final Side side) {
    return tags.getOrDefault(side, Set.of());
  }

  public SideStats statsOf(final Side side) {
    return stats.getOrDefault(side, SideStats.NONE);
  }

  public boolean wonBy(final Side side) {
    return winner.equals(Optional.of(side));
  }

  public double seconds() {
    return ticks / 20.0;
  }
}
