package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MatchupRowTest {

  private static final Matchup DUEL = Matchup.chosen("adult-hunter-1").get(0);

  static RoundResult round(
      final String key,
      final Optional<Side> winner,
      final int ticks,
      final DownLog.Summary downs,
      final double health) {
    return new RoundResult(
        key,
        winner,
        ticks,
        Map.of(Side.VAMPIRES, new Tally.Blows(1, 2.0F, 0, 0.0F)),
        Map.of(Side.VAMPIRES, Set.of(), Side.HUNTERS, Set.of()),
        downs,
        Map.of(
            Side.VAMPIRES,
            new SideStats(1, 60.0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, Map.of(), Map.of()),
            Side.HUNTERS,
            new SideStats(1, 24.0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4, Map.of(), Map.of())),
        health < 0 ? OptionalDouble.empty() : OptionalDouble.of(health));
  }

  @ParameterizedTest(name = "{0} vampire wins, {1} hunter wins, {2} draws: share {3}, hunters {4}")
  @CsvSource({"3, 1, 0, 0.75, 0.25", "0, 2, 2, 0.0, 1.0", "0, 0, 3, 0.0, 0.0"})
  void shares(
      final int vampires,
      final int hunters,
      final int draws,
      final double share,
      final double hunterShare) {
    final List<RoundResult> results = new ArrayList<>();
    for (int i = 0; i < vampires; i++) {
      results.add(round(DUEL.key(), Optional.of(Side.VAMPIRES), 600, DownLog.Summary.NONE, 0.5));
    }
    for (int i = 0; i < hunters; i++) {
      results.add(round(DUEL.key(), Optional.of(Side.HUNTERS), 600, DownLog.Summary.NONE, 0.3));
    }
    for (int i = 0; i < draws; i++) {
      results.add(round(DUEL.key(), Optional.empty(), 3600, DownLog.Summary.NONE, -1));
    }
    results.add(round("someone-else-1", Optional.of(Side.HUNTERS), 10, DownLog.Summary.NONE, 1));
    final MatchupRow row = MatchupRow.of(DUEL, results);
    assertEquals(vampires + hunters + draws, row.rounds());
    assertEquals(draws, row.draws());
    assertEquals(share, row.vampireShare(), 1e-9);
    assertEquals(hunterShare, row.share(Side.HUNTERS), 1e-9);
    assertEquals(2.5, row.spawnHealthRatio(), 1e-9);
    assertEquals(2.0, row.castsPerRound(Side.VAMPIRES), 1e-9);
    assertEquals(4.0, row.castsPerRound(Side.HUNTERS), 1e-9);
  }

  @ParameterizedTest(name = "stakes after {0} and {1} seconds average {2}")
  @CsvSource({"2.0, 4.0, 3.0", "1.0, -1, 1.0", "-1, -1, -1"})
  void stakes(final double first, final double second, final double average) {
    final List<RoundResult> results = new ArrayList<>();
    for (final double seconds : new double[] {first, second}) {
      results.add(
          round(
              DUEL.key(),
              Optional.of(Side.HUNTERS),
              400,
              new DownLog.Summary(
                  1,
                  seconds < 0 ? 0 : 1,
                  0,
                  seconds < 0 ? OptionalDouble.empty() : OptionalDouble.of(seconds)),
              0.4));
    }
    final MatchupRow row = MatchupRow.of(DUEL, results);
    assertEquals(average, row.averageSecondsToStake().orElse(-1), 1e-9);
    assertEquals(2, row.downed());
    assertEquals(0.4, row.winnerHealth(), 1e-9);
    assertEquals(20.0, row.averageSeconds(), 1e-9);
  }
}
