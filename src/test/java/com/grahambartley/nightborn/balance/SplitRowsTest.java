package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SplitRowsTest {

  private static RoundResult round(final String key, final Side winner, final String kit) {
    return new RoundResult(
        key,
        Optional.of(winner),
        600,
        Map.of(),
        Map.of(
            Side.HUNTERS,
            Set.of(SplitRows.HUNTER_KIT + kit, "hunter path nightborn:slayer"),
            Side.VAMPIRES,
            Set.of(SplitRows.pair(SplitRows.VAMPIRE_BLOODLINES, Set.of("nightborn:noble")))));
  }

  @ParameterizedTest(
      name = "{0} stake wins of {1} and {2} crossbow wins of {3}: stake {4}, off by {5}")
  @CsvSource({
    "20, 30, 0, 10, 0.6667, 0.1667, true",
    "5, 10, 5, 10, 0.5, 0.0, false",
    "40, 40, 0, 40, 1.0, 0.5, true"
  })
  void splitsADuelByKit(
      final int stakeWins,
      final int stakeRounds,
      final int crossbowWins,
      final int crossbowRounds,
      final double stakeShare,
      final double offBy,
      final boolean measured) {
    final Matchup duel = Matchup.chosen("adult-hunter-1").get(0);
    final Matchup threes = Matchup.chosen("adult-hunter-3").get(0);
    final List<RoundResult> results = new ArrayList<>();
    for (int i = 0; i < stakeRounds; i++) {
      results.add(
          round(duel.key(), i < stakeWins ? Side.VAMPIRES : Side.HUNTERS, "nightborn:stake"));
    }
    for (int i = 0; i < crossbowRounds; i++) {
      results.add(
          round(duel.key(), i < crossbowWins ? Side.VAMPIRES : Side.HUNTERS, "nightborn:crossbow"));
    }
    results.add(round(threes.key(), Side.VAMPIRES, "nightborn:stake"));
    final List<MatchupRow> rows =
        List.of(MatchupRow.of(duel, results), MatchupRow.of(threes, results));
    final List<SplitRows.Row> splits = SplitRows.of(rows, results);
    assertEquals(3, splits.size());
    final SplitRows.Row stake =
        splits.stream()
            .filter(split -> split.split().equals("hunter kit nightborn:stake"))
            .findFirst()
            .orElseThrow();
    assertEquals(stakeRounds, stake.rounds());
    assertEquals(stakeShare, stake.vampireShare(), 1e-3);
    assertEquals(offBy, stake.offBy(), 1e-3);
    assertEquals(measured, stake.measured());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "'hunter kit '",
    "'hunter paths '",
    "'vampire bloodlines '",
    "'hunter main hand '",
    "'hunter close hand '",
    "'hunter off hand '"
  })
  void splitsByEveryTagFamily(final String prefix) {
    assertEquals(true, SplitRows.SPLITS.contains(prefix));
  }

  @ParameterizedTest(name = "lines {0} pair as {1}")
  @CsvSource({
    "'nightborn:slayer,nightborn:faithful', hunter paths nightborn:faithful+nightborn:slayer",
    "nightborn:seeker, hunter paths nightborn:seeker",
    "'', hunter paths none"
  })
  void pair(final String lines, final String want) {
    assertEquals(
        want,
        SplitRows.pair(
            SplitRows.HUNTER_PATHS, lines.isBlank() ? Set.of() : Set.of(lines.split(","))));
  }
}
