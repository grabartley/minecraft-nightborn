package com.grahambartley.nightborn.balance;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

public record MatchupRow(
    Matchup matchup,
    int rounds,
    int vampireWins,
    int hunterWins,
    double averageSeconds,
    Map<Side, Tally.Blows> blows,
    Map<Side, SideStats> stats,
    int downed,
    int staked,
    int rose,
    OptionalDouble averageSecondsToStake,
    double winnerHealth) {

  public static MatchupRow of(final Matchup matchup, final List<RoundResult> all) {
    final List<RoundResult> mine =
        all.stream().filter(result -> result.matchup().equals(matchup.key())).toList();
    final Map<Side, Tally.Blows> blows = new EnumMap<>(Side.class);
    final Map<Side, SideStats> stats = new EnumMap<>(Side.class);
    for (final Side side : Side.values()) {
      blows.put(side, Tally.Blows.NONE);
      stats.put(side, SideStats.NONE);
    }
    double seconds = 0.0;
    int downed = 0;
    int staked = 0;
    int rose = 0;
    double toStake = 0.0;
    int stakings = 0;
    double health = 0.0;
    int healthRounds = 0;
    for (final RoundResult result : mine) {
      for (final Side side : Side.values()) {
        blows.put(side, blows.get(side).plus(result.blowsOf(side)));
        stats.put(side, stats.get(side).plus(result.statsOf(side)));
      }
      seconds += result.seconds();
      downed += result.downs().downed();
      staked += result.downs().staked();
      rose += result.downs().rose();
      if (result.downs().secondsToStake().isPresent()) {
        toStake += result.downs().secondsToStake().getAsDouble();
        stakings++;
      }
      if (result.winnerHealth().isPresent()) {
        health += result.winnerHealth().getAsDouble();
        healthRounds++;
      }
    }
    return new MatchupRow(
        matchup,
        mine.size(),
        (int) mine.stream().filter(result -> result.wonBy(Side.VAMPIRES)).count(),
        (int) mine.stream().filter(result -> result.wonBy(Side.HUNTERS)).count(),
        mine.isEmpty() ? 0.0 : seconds / mine.size(),
        blows,
        stats,
        downed,
        staked,
        rose,
        stakings == 0 ? OptionalDouble.empty() : OptionalDouble.of(toStake / stakings),
        healthRounds == 0 ? 0.0 : health / healthRounds);
  }

  public int decided() {
    return vampireWins + hunterWins;
  }

  public int draws() {
    return rounds - decided();
  }

  public double vampireShare() {
    return decided() == 0 ? 0.0 : (double) vampireWins / decided();
  }

  public double share(final Side side) {
    if (decided() == 0) {
      return 0.0;
    }
    return side == Side.VAMPIRES ? vampireShare() : 1.0 - vampireShare();
  }

  public SideStats statsOf(final Side side) {
    return stats.get(side);
  }

  public Tally.Blows blowsOf(final Side side) {
    return blows.get(side);
  }

  public double castsPerRound(final Side side) {
    return rounds == 0 ? 0.0 : (double) statsOf(side).casts() / rounds;
  }

  public double spawnHealthRatio() {
    final double hunter = statsOf(Side.HUNTERS).averageSpawnHealth();
    return hunter <= 0.0 ? 0.0 : statsOf(Side.VAMPIRES).averageSpawnHealth() / hunter;
  }
}
