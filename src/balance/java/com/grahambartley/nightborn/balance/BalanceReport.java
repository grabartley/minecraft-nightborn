package com.grahambartley.nightborn.balance;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class BalanceReport {

  public record TagRow(String tag, int rounds, int wins) {

    public double share() {
      return rounds == 0 ? 0.0 : (double) wins / rounds;
    }
  }

  private final List<MatchupRow> rows;
  private final List<SplitRows.Row> splits;
  private final TierGrid grid;
  private final List<PassRule.Check> checks;
  private final List<TagRow> tags;

  public BalanceReport(final List<Matchup> matchups, final List<RoundResult> results) {
    rows = matchups.stream().map(matchup -> MatchupRow.of(matchup, results)).toList();
    splits = SplitRows.of(rows, results);
    grid = new TierGrid(rows);
    checks = PassRule.checks(rows, splits);
    tags = tags(results);
  }

  public List<MatchupRow> rows() {
    return rows;
  }

  public List<SplitRows.Row> splits() {
    return splits;
  }

  public TierGrid grid() {
    return grid;
  }

  public List<PassRule.Check> checks() {
    return checks;
  }

  public List<TagRow> tags() {
    return tags;
  }

  public boolean passes() {
    return checks.stream().allMatch(PassRule.Check::passes);
  }

  public String markdown() {
    return ReportMarkdown.render(this);
  }

  private static List<TagRow> tags(final List<RoundResult> results) {
    final Map<String, int[]> counts = new TreeMap<>();
    for (final RoundResult result : results) {
      if (result.winner().isEmpty()) {
        continue;
      }
      for (final Side side : Side.values()) {
        for (final String tag : result.tagsOf(side)) {
          final int[] count = counts.computeIfAbsent(tag, key -> new int[2]);
          count[0]++;
          if (result.wonBy(side)) {
            count[1]++;
          }
        }
      }
    }
    final List<TagRow> out = new ArrayList<>();
    counts.forEach((tag, count) -> out.add(new TagRow(tag, count[0], count[1])));
    return out;
  }
}
