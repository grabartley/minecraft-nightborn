package com.grahambartley.nightborn.balance;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;

public final class ReportMarkdown {

  private ReportMarkdown() {}

  public static String render(final BalanceReport report) {
    final StringBuilder out = new StringBuilder("# Fight Balance Report\n");
    for (final Scene scene : Scene.values()) {
      scene(out, scene, report.rows());
    }
    measures(out, report.rows());
    grid(out, report.grid());
    splits(out, report.splits());
    powers(out, report.rows());
    shots(out, report.rows());
    damage(out, report.rows());
    tags(out, report.tags());
    checks(out, report.checks());
    return out.toString();
  }

  private static void scene(
      final StringBuilder out, final Scene scene, final List<MatchupRow> rows) {
    final List<MatchupRow> mine =
        rows.stream().filter(row -> row.matchup().scene() == scene).toList();
    if (mine.isEmpty()) {
      return;
    }
    out.append("\n## ").append(scene.title()).append("\n\n");
    out.append(
        "| Matchup | Rounds | Vampire wins | Hunter wins | Draws | Vampire share | Avg seconds"
            + " | Downed | Staked | Rose | Seconds to stake | Vampire melee hits (share)"
            + " | Hunter melee hits (share) |\n");
    out.append("|---|---|---|---|---|---|---|---|---|---|---|---|---|\n");
    for (final MatchupRow row : mine) {
      out.append(
          String.format(
              Locale.ROOT,
              "| %s | %d | %d | %d | %d | %s | %.1f | %d | %d | %d | %s | %d (%s) | %d (%s) |\n",
              row.matchup().key(),
              row.rounds(),
              row.vampireWins(),
              row.hunterWins(),
              row.draws(),
              percent(row.vampireShare()),
              row.averageSeconds(),
              row.downed(),
              row.staked(),
              row.rose(),
              row.averageSecondsToStake().stream()
                  .mapToObj(seconds -> String.format(Locale.ROOT, "%.1f", seconds))
                  .findFirst()
                  .orElse("-"),
              row.blowsOf(Side.VAMPIRES).meleeHits(),
              percent(row.blowsOf(Side.VAMPIRES).meleeShare()),
              row.blowsOf(Side.HUNTERS).meleeHits(),
              percent(row.blowsOf(Side.HUNTERS).meleeShare())));
    }
  }

  private static void measures(final StringBuilder out, final List<MatchupRow> rows) {
    out.append("\n## How Each Side Fights\n\n");
    out.append(
        "| Matchup | Vampire health | Hunter health | Vampire healed | Hunter healed"
            + " | Hunter window damage | Vampire weakened | Powers stopped | Vampire in reach"
            + " | Hunter in reach | Vampires a target | Hunters a target | Leaves and returns"
            + " | Vampire powers a minute | Hunter powers a minute | Winner's health |\n");
    out.append("|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|\n");
    for (final MatchupRow row : rows) {
      final SideStats vampires = row.statsOf(Side.VAMPIRES);
      final SideStats hunters = row.statsOf(Side.HUNTERS);
      out.append(
          String.format(
              Locale.ROOT,
              "| %s | %.1f | %.1f | %s | %s | %s | %s | %s | %s | %s | %s | %s | %.2f | %.2f"
                  + " | %.2f | %s |\n",
              row.matchup().key(),
              vampires.averageSpawnHealth(),
              hunters.averageSpawnHealth(),
              percent(vampires.healedShare()),
              percent(hunters.healedShare()),
              percent(hunters.windowShare()),
              percent(vampires.weakenedShare()),
              percent(vampires.powersStoppedShare()),
              percent(vampires.reachShare()),
              percent(hunters.reachShare()),
              focus(row, vampires),
              focus(row, hunters),
              vampires.returnsPerFighter(),
              vampires.castsPerFighterMinute(),
              hunters.castsPerFighterMinute(),
              percent(row.winnerHealth())));
    }
  }

  private static String focus(final MatchupRow row, final SideStats stats) {
    return Focus.counts(row.matchup().size())
        ? String.format(Locale.ROOT, "%.2f", stats.attackersPerTarget())
        : "-";
  }

  private static void grid(final StringBuilder out, final TierGrid grid) {
    out.append(
        "\n## Tier Grid\n\nVampire win share and average seconds, open ground, one against one.\n\n");
    out.append("| Stage |");
    Tier.RANKS.forEach(rank -> out.append(' ').append(Tier.name(rank)).append(" |"));
    out.append("\n|---|---|---|---|---|\n");
    for (int stage = 0; stage < Tier.STAGES.size(); stage++) {
      out.append("| ").append(Tier.name(Tier.stage(stage))).append(" |");
      for (int rank = 0; rank < Tier.RANKS.size(); rank++) {
        final Optional<MatchupRow> cell = grid.cell(stage, rank);
        out.append(' ')
            .append(
                cell.map(
                        row ->
                            String.format(
                                Locale.ROOT,
                                "%s in %.1f s",
                                percent(row.vampireShare()),
                                row.averageSeconds()))
                    .orElse("-"))
            .append(" |");
      }
      out.append('\n');
    }
  }

  private static void splits(final StringBuilder out, final List<SplitRows.Row> splits) {
    out.append("\n## By Kit, Path and Bloodline\n\n");
    if (splits.stream().noneMatch(SplitRows.Row::measured)) {
      out.append(
          String.format(
              Locale.ROOT,
              "No split reached %d rounds, so none is judged. Run more rounds to judge kits,"
                  + " paths and bloodlines.%n%n",
              SplitRows.MIN_ROUNDS));
    }
    out.append("| Matchup | Split | Rounds | Vampire share | Avg seconds | Judged |\n");
    out.append("|---|---|---|---|---|---|\n");
    for (final SplitRows.Row split : splits) {
      out.append(
          String.format(
              Locale.ROOT,
              "| %s | %s | %d | %s | %.1f | %s |\n",
              split.matchup(),
              split.split(),
              split.rounds(),
              percent(split.vampireShare()),
              split.seconds(),
              split.measured() ? "yes" : "too few to judge"));
    }
  }

  private static void powers(final StringBuilder out, final List<MatchupRow> rows) {
    out.append("\n## Powers Used\n\nSuccessful casts of each power, a fighter a minute.\n\n");
    out.append("| Matchup | Side | Power | Casts | A fighter a minute |\n|---|---|---|---|---|\n");
    for (final MatchupRow row : rows) {
      for (final Side side : Side.values()) {
        final SideStats stats = row.statsOf(side);
        for (final Map.Entry<String, Integer> power : stats.powers().entrySet()) {
          out.append(
              String.format(
                  Locale.ROOT,
                  "| %s | %s | %s | %d | %.2f |\n",
                  row.matchup().key(),
                  side.label(),
                  power.getKey(),
                  power.getValue(),
                  stats.powerPerFighterMinute(power.getKey())));
        }
      }
    }
  }

  private static void shots(final StringBuilder out, final List<MatchupRow> rows) {
    out.append(
        "\n## Ranged Weapons\n\nShots fired in the four same-tier duels, and the shots that"
            + " caught a vampire winding up and interrupted it.\n\n");
    out.append("| Matchup | Weapon | Shots | Interrupts | Share |\n|---|---|---|---|---|\n");
    for (final ShotRows.Row row : ShotRows.of(rows)) {
      out.append(
          String.format(
              Locale.ROOT,
              "| %s | %s | %d | %d | %s |\n",
              row.matchup(),
              row.weapon(),
              row.shots(),
              row.interrupts(),
              percent(row.share())));
    }
  }

  private static void damage(final StringBuilder out, final List<MatchupRow> rows) {
    out.append(
        "\n## Damage by Source\n\n| Matchup | Side hurt | Damage type | Damage |\n|---|---|---|---|\n");
    for (final MatchupRow row : rows) {
      for (final Side side : Side.values()) {
        final Map<String, Double> byType = row.statsOf(side).takenByType();
        for (final String type : new TreeSet<>(byType.keySet())) {
          out.append(
              String.format(
                  Locale.ROOT,
                  "| %s | %s | %s | %.1f |\n",
                  row.matchup().key(),
                  side.label(),
                  type,
                  byType.get(type)));
        }
      }
    }
  }

  private static void tags(final StringBuilder out, final List<BalanceReport.TagRow> tags) {
    out.append("\n## Kit, Path, Bloodline, Temperament or Power\n\n");
    out.append("| Tag | Rounds | Wins | Share |\n|---|---|---|---|\n");
    for (final BalanceReport.TagRow tag : tags) {
      out.append(
          String.format(
              Locale.ROOT,
              "| %s | %d | %d | %s |\n",
              tag.tag(),
              tag.rounds(),
              tag.wins(),
              percent(tag.share())));
    }
  }

  private static void checks(final StringBuilder out, final List<PassRule.Check> checks) {
    out.append(
        "\n## Pass Rule\n\n| Measure | Subject | Value | 95% range | Band | Pass | Settled |\n"
            + "|---|---|---|---|---|---|---|\n");
    for (final PassRule.Check check : checks) {
      out.append(
          String.format(
              Locale.ROOT,
              "| %s | %s | %s | %s | %s | %s | %s |\n",
              check.measure(),
              check.subject(),
              check.band().format(check.value()),
              check.winShare()
                  ? check.band().format(check.range().low())
                      + " to "
                      + check.band().format(check.range().high())
                  : "",
              check.band().text(),
              check.verdict(),
              check.settled() ? "yes" : "no"));
    }
  }

  private static String percent(final double share) {
    return String.format(Locale.ROOT, "%.0f%%", share * 100.0);
  }
}
