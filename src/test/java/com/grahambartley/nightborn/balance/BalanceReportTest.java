package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BalanceReportTest {

  private static final Matchup DUEL = Matchup.chosen("adult-hunter-1").get(0);

  private static List<RoundResult> rounds(
      final int vampireWins, final int hunterWins, final int draws) {
    final List<RoundResult> rounds = new ArrayList<>();
    final Map<Side, Set<String>> tags =
        Map.of(Side.HUNTERS, Set.of("hunter kit nightborn:stake"), Side.VAMPIRES, Set.of());
    for (int i = 0; i < vampireWins + hunterWins + draws; i++) {
      final Optional<Side> winner =
          i < vampireWins
              ? Optional.of(Side.VAMPIRES)
              : i < vampireWins + hunterWins ? Optional.of(Side.HUNTERS) : Optional.empty();
      rounds.add(new RoundResult(DUEL.key(), winner, 500, Map.of(), tags));
    }
    return rounds;
  }

  @ParameterizedTest(
      name = "{0} v {1} with {2} draws gives a kit row of {3} decided rounds, {4} won")
  @CsvSource({"10, 10, 0, 20, 10", "3, 1, 2, 4, 1", "0, 0, 1, 0, 0"})
  void tags(
      final int vampireWins,
      final int hunterWins,
      final int draws,
      final int decided,
      final int kitWins) {
    final BalanceReport report =
        new BalanceReport(List.of(DUEL), rounds(vampireWins, hunterWins, draws));
    assertEquals(1, report.rows().size());
    assertEquals(vampireWins + hunterWins + draws, report.rows().get(0).rounds());
    if (decided == 0) {
      assertEquals(List.of(), report.tags());
    } else {
      final BalanceReport.TagRow kit = report.tags().get(0);
      assertEquals("hunter kit nightborn:stake", kit.tag());
      assertEquals(decided, kit.rounds());
      assertEquals(kitWins, kit.wins());
    }
    assertEquals(false, report.passes());
  }

  @ParameterizedTest(name = "the report for {0} rounds carries every section")
  @CsvSource({"4", "0"})
  void markdown(final int rounds) {
    final String markdown = new BalanceReport(List.of(DUEL), rounds(rounds, 0, 0)).markdown();
    for (final String heading :
        List.of(
            "## Open ground at night",
            "## How Each Side Fights",
            "## Tier Grid",
            "## By Kit, Path and Bloodline",
            "## Powers Used",
            "## Damage by Source",
            "## Kit, Path, Bloodline, Temperament or Power",
            "## Pass Rule")) {
      assertEquals(true, markdown.contains(heading), heading);
    }
    assertEquals(true, markdown.contains(DUEL.key()));
  }
}
