package com.grahambartley.nightborn.balance;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

public final class SplitRows {

  public static final int MIN_ROUNDS = 30;
  public static final String HUNTER_KIT = "hunter kit ";
  public static final String HUNTER_PATHS = "hunter paths ";
  public static final String VAMPIRE_BLOODLINES = "vampire bloodlines ";
  public static final List<String> SPLITS =
      List.of(
          HUNTER_KIT,
          HUNTER_PATHS,
          VAMPIRE_BLOODLINES,
          HandTags.MAIN_HAND,
          HandTags.CLOSE_HAND,
          HandTags.OFF_HAND);

  public record Row(
      String matchup,
      String split,
      int rounds,
      int vampireWins,
      int decided,
      double seconds,
      double matchupShare) {

    public double vampireShare() {
      return decided == 0 ? 0.0 : (double) vampireWins / decided;
    }

    public boolean measured() {
      return rounds >= MIN_ROUNDS;
    }

    public double offBy() {
      return Math.abs(vampireShare() - matchupShare);
    }
  }

  private SplitRows() {}

  public static String pair(final String prefix, final Collection<String> lines) {
    return prefix + (lines.isEmpty() ? "none" : String.join("+", new TreeSet<>(lines)));
  }

  public static List<Row> of(final List<MatchupRow> rows, final List<RoundResult> results) {
    final List<Row> out = new ArrayList<>();
    for (final MatchupRow row : rows) {
      if (row.matchup().size() != 1) {
        continue;
      }
      final String key = row.matchup().key();
      final Map<String, List<RoundResult>> groups = new TreeMap<>();
      for (final RoundResult result : results) {
        if (!result.matchup().equals(key)) {
          continue;
        }
        for (final Side side : Side.values()) {
          for (final String tag : result.tagsOf(side)) {
            if (SPLITS.stream().anyMatch(tag::startsWith)) {
              groups.computeIfAbsent(tag, ignored -> new ArrayList<>()).add(result);
            }
          }
        }
      }
      groups.forEach((split, mine) -> out.add(row(key, split, mine, row.vampireShare())));
    }
    return out;
  }

  private static Row row(
      final String matchup,
      final String split,
      final List<RoundResult> mine,
      final double matchupShare) {
    final int vampireWins = (int) mine.stream().filter(r -> r.wonBy(Side.VAMPIRES)).count();
    final int hunterWins = (int) mine.stream().filter(r -> r.wonBy(Side.HUNTERS)).count();
    final double seconds = mine.stream().mapToDouble(RoundResult::seconds).average().orElse(0.0);
    return new Row(
        matchup, split, mine.size(), vampireWins, vampireWins + hunterWins, seconds, matchupShare);
  }
}
