package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.balance.Band.Unit;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

public final class PassRule {

  public record Check(
      String measure, String subject, double value, Band band, boolean judged, int rounds) {

    public Check(
        final String measure,
        final String subject,
        final double value,
        final Band band,
        final boolean judged) {
      this(measure, subject, value, band, judged, 0);
    }

    public boolean winShare() {
      return rounds > 0;
    }

    public WinRange range() {
      return WinRange.of(value, rounds);
    }

    public boolean settled() {
      return !winShare() || range().settles(band);
    }

    public boolean passes() {
      return judged && band.contains(value);
    }

    public String verdict() {
      if (!judged) {
        return "too few";
      }
      return passes() ? "yes" : "no";
    }
  }

  static final Band DUEL_SECONDS = Band.between(30.0, 60.0, Unit.SECONDS);
  static final Band LONE_DUEL = Band.between(0.55, 0.65, Unit.SHARE);
  static final Band TIER_SPREAD = Band.between(0.0, 0.10, Unit.SHARE);
  static final Band THREES = Band.between(0.45, 0.55, Unit.SHARE);
  static final Band LORD_RAID = Band.between(0.45, 0.55, Unit.SHARE);
  static final Band LORD_SECONDS = Band.between(60.0, 120.0, Unit.SECONDS);
  static final Band FIVES = Band.between(0.35, 0.45, Unit.SHARE);
  static final Band PREPARED = Band.between(0.30, 0.40, Unit.SHARE);
  static final Band HOUSE = Band.between(0.60, 0.70, Unit.SHARE);
  static final Band SUNLIGHT = Band.between(0.25, 0.35, Unit.SHARE);
  static final Band ONE_TIER = Band.between(0.70, 0.85, Unit.SHARE);
  static final Band TWO_TIERS = Band.atLeast(0.95, Unit.SHARE);
  static final Band WINNER_HEALTH = Band.under(0.45, Unit.SHARE);
  static final Band SPLIT_SPREAD = Band.between(0.0, 0.10, Unit.SHARE);
  static final Band WINDOW = Band.atLeast(0.40, Unit.SHARE);
  static final Band HEALED = Band.between(0.20, 0.30, Unit.SHARE);
  static final Band WEAKENED = Band.under(0.45, Unit.SHARE);
  static final Band POWERS_STOPPED = Band.under(0.25, Unit.SHARE);
  static final Band POWERS = Band.atLeast(3.0, Unit.COUNT);
  static final Band PLAYER_SHARE = Band.between(0.40, 0.60, Unit.SHARE);
  static final Band HEALTH_RATIO = Band.between(2.0, 3.0, Unit.TIMES);
  static final Band RETURNS = Band.atLeast(2.0, Unit.COUNT);

  private PassRule() {}

  public static List<Check> checks(final List<MatchupRow> rows, final List<SplitRows.Row> splits) {
    final List<Check> checks = new ArrayList<>();
    final List<MatchupRow> duels = sameTier(rows, Scene.OPEN, 1);
    each(
        checks, "Same-tier duel, average seconds", duels, DUEL_SECONDS, MatchupRow::averageSeconds);
    shares(
        checks,
        "Lone duel, open ground at night, vampire share",
        duels,
        LONE_DUEL,
        MatchupRow::vampireShare);
    checks.add(spread(duels));
    shares(
        checks,
        "Three against three, open ground at night",
        sameTier(rows, Scene.OPEN, 3),
        THREES,
        MatchupRow::vampireShare);
    shares(
        checks,
        "Five against five, open ground at night",
        sameTier(rows, Scene.OPEN, 5),
        FIVES,
        MatchupRow::vampireShare);
    shares(
        checks,
        "Prepared ground, duel",
        sameTier(rows, Scene.PREPARED, 1),
        PREPARED,
        MatchupRow::vampireShare);
    shares(
        checks,
        "A vampire's house, duel",
        sameTier(rows, Scene.HOUSE, 1),
        HOUSE,
        MatchupRow::vampireShare);
    shares(
        checks,
        "Sunlight in reach, duel",
        sameTier(rows, Scene.SUNLIGHT, 1),
        SUNLIGHT,
        MatchupRow::vampireShare);
    shares(checks, "One tier above", gap(rows, 1, 1), ONE_TIER, PassRule::higherShare);
    shares(
        checks,
        "Two tiers above",
        gap(rows, 2, Integer.MAX_VALUE),
        TWO_TIERS,
        PassRule::higherShare);
    each(
        checks,
        "Winner's health left after a same-tier duel",
        duels,
        WINNER_HEALTH,
        MatchupRow::winnerHealth);
    for (final SplitRows.Row split : splits) {
      if (judgesSplit(split, duels)) {
        checks.add(
            new Check(
                "Any kit or pair of paths in a same-tier duel",
                split.matchup() + ", " + split.split(),
                split.offBy(),
                SPLIT_SPREAD,
                split.measured()));
      }
    }
    each(
        checks,
        "Hunter damage inside a window",
        duels,
        WINDOW,
        row -> row.statsOf(Side.HUNTERS).windowShare());
    each(
        checks,
        "Vampire damage healed back",
        duels,
        HEALED,
        row -> row.statsOf(Side.VAMPIRES).healedShare());
    each(
        checks,
        "Vampire weakened at all",
        duels,
        WEAKENED,
        row -> row.statsOf(Side.VAMPIRES).weakenedShare());
    each(
        checks,
        "Vampire with powers stopped",
        duels,
        POWERS_STOPPED,
        row -> row.statsOf(Side.VAMPIRES).powersStoppedShare());
    each(
        checks,
        "Powers used in a duel, vampires",
        duels,
        POWERS,
        row -> row.castsPerRound(Side.VAMPIRES));
    each(
        checks,
        "Powers used in a duel, hunters",
        duels,
        POWERS,
        row -> row.castsPerRound(Side.HUNTERS));
    final List<MatchupRow> players =
        rows.stream()
            .filter(row -> row.matchup().playerSide().isPresent() && row.matchup().sameTier())
            .toList();
    shares(
        checks,
        "Player-like fighter against an NPC of its tier, share",
        players,
        PLAYER_SHARE,
        row -> row.share(row.matchup().playerSide().orElseThrow()));
    each(
        checks,
        "Player-like fighter against an NPC of its tier, seconds",
        players,
        DUEL_SECONDS,
        MatchupRow::averageSeconds);
    shares(
        checks,
        "A lord against a raid leader and three Masters",
        rows.stream().filter(row -> row.matchup().lordAgainstARaid()).toList(),
        LORD_RAID,
        row -> row.share(Side.VAMPIRES));
    each(
        checks,
        "A lord against a player-like Master, seconds",
        rows.stream().filter(row -> row.matchup().lordAgainstAPlayer()).toList(),
        LORD_SECONDS,
        MatchupRow::averageSeconds);
    each(
        checks,
        "Two player-like fighters of the same tier, seconds",
        rows.stream().filter(row -> row.matchup().playerDuel()).toList(),
        DUEL_SECONDS,
        MatchupRow::averageSeconds);
    each(
        checks,
        "Vampire health at spawn against hunter health",
        duels,
        HEALTH_RATIO,
        MatchupRow::spawnHealthRatio);
    each(
        checks,
        "Vampire leaves and returns in a duel",
        duels,
        RETURNS,
        row -> row.statsOf(Side.VAMPIRES).returnsPerFighter());
    return checks;
  }

  static double higherShare(final MatchupRow row) {
    return row.share(row.matchup().tierGap().orElse(0) > 0 ? Side.VAMPIRES : Side.HUNTERS);
  }

  private static boolean judgesSplit(final SplitRows.Row split, final List<MatchupRow> duels) {
    final boolean hunterSplit =
        split.split().startsWith(SplitRows.HUNTER_KIT)
            || split.split().startsWith(SplitRows.HUNTER_PATHS);
    return hunterSplit
        && duels.stream().anyMatch(row -> row.matchup().key().equals(split.matchup()));
  }

  private static Check spread(final List<MatchupRow> duels) {
    final double high = duels.stream().mapToDouble(MatchupRow::vampireShare).max().orElse(0.0);
    final double low = duels.stream().mapToDouble(MatchupRow::vampireShare).min().orElse(0.0);
    return new Check(
        "Same-tier duel share across the four tiers",
        "all tiers",
        high - low,
        TIER_SPREAD,
        duels.size() == Tier.STAGES.size());
  }

  private static List<MatchupRow> sameTier(
      final List<MatchupRow> rows, final Scene scene, final int size) {
    return rows.stream()
        .filter(row -> row.matchup().sameTierNpc(scene, size) && row.rounds() > 0)
        .toList();
  }

  private static List<MatchupRow> gap(final List<MatchupRow> rows, final int low, final int high) {
    return rows.stream()
        .filter(
            row -> {
              final int gap = Math.abs(row.matchup().tierGap().orElse(0));
              return row.matchup().crossTier() && gap >= low && gap <= high && row.rounds() > 0;
            })
        .toList();
  }

  private static void shares(
      final List<Check> checks,
      final String measure,
      final List<MatchupRow> rows,
      final Band band,
      final ToDoubleFunction<MatchupRow> value) {
    for (final MatchupRow row : rows) {
      checks.add(
          new Check(
              measure,
              row.matchup().key(),
              value.applyAsDouble(row),
              band,
              row.decided() > 0,
              row.decided()));
    }
  }

  private static void each(
      final List<Check> checks,
      final String measure,
      final List<MatchupRow> rows,
      final Band band,
      final ToDoubleFunction<MatchupRow> value) {
    for (final MatchupRow row : rows) {
      checks.add(
          new Check(
              measure, row.matchup().key(), value.applyAsDouble(row), band, row.decided() > 0));
    }
  }
}
