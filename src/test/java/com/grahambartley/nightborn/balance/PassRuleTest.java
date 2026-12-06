package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PassRuleTest {

  private static List<RoundResult> rounds(final String key, final int vampireWins, final int of) {
    final List<RoundResult> results = new ArrayList<>();
    for (int i = 0; i < of; i++) {
      results.add(
          MatchupRowTest.round(
              key,
              Optional.of(i < vampireWins ? Side.VAMPIRES : Side.HUNTERS),
              900,
              DownLog.Summary.NONE,
              0.4));
    }
    return results;
  }

  private static Optional<PassRule.Check> check(
      final List<PassRule.Check> checks, final String measure, final String subject) {
    return checks.stream()
        .filter(check -> check.measure().equals(measure) && check.subject().equals(subject))
        .findFirst();
  }

  @ParameterizedTest(name = "{0} winning {1} of {2}, {3}: settled {4}")
  @CsvSource(
      delimiter = ';',
      value = {
        "adult-hunter-1;60;100;Lone duel, open ground at night, vampire share;no",
        "adult-hunter-1;10;100;Lone duel, open ground at night, vampire share;yes",
        "adult-hunter-1;600;1000;Lone duel, open ground at night, vampire share;yes",
        "adult-veteran-1;20;100;One tier above;no",
        "adult-hunter-1;60;100;Same-tier duel, average seconds;yes"
      })
  void settled(
      final String key,
      final int vampireWins,
      final int of,
      final String measure,
      final String settled) {
    final Matchup matchup = Matchup.chosen(key).get(0);
    final MatchupRow row = MatchupRow.of(matchup, rounds(key, vampireWins, of));
    final PassRule.Check check =
        check(PassRule.checks(List.of(row), List.of()), measure, key).orElseThrow();
    assertEquals("yes".equals(settled), check.settled());
  }

  @ParameterizedTest(name = "{0} winning {1} of {2} gives {3}: {4}")
  @CsvSource(
      delimiter = ';',
      value = {
        "adult-hunter-1;6;10;Lone duel, open ground at night, vampire share;yes",
        "adult-hunter-1;7;10;Lone duel, open ground at night, vampire share;no",
        "adult-hunter-3;5;10;Three against three, open ground at night;yes",
        "adult-hunter-5;4;10;Five against five, open ground at night;yes",
        "adult-hunter-5;5;10;Five against five, open ground at night;no",
        "adult-hunter-1-prepared;3;10;Prepared ground, duel;yes",
        "adult-hunter-1-house;7;10;A vampire's house, duel;yes",
        "adult-hunter-1-sunlight;4;10;Sunlight in reach, duel;no",
        "adult-initiate-1;8;10;One tier above;yes",
        "adult-veteran-1;2;10;One tier above;yes",
        "adult-veteran-1;8;10;One tier above;no",
        "fledgling-master-1;0;20;Two tiers above;yes",
        "ancient-initiate-1;9;10;Two tiers above;no",
        "player-adult-hunter-1;5;10;Player-like fighter against an NPC of its tier, share;yes",
        "adult-player-hunter-1;9;10;Player-like fighter against an NPC of its tier, share;no",
        "adult-hunter-1;6;10;Same-tier duel, average seconds;yes",
        "adult-hunter-1;6;10;Vampire health at spawn against hunter health;yes",
        "adult-hunter-1;6;10;Winner's health left after a same-tier duel;yes",
        "adult-hunter-1;6;10;Powers used in a duel, vampires;no",
        "adult-hunter-1;6;10;Powers used in a duel, hunters;yes",
        "adult-hunter-1;6;10;Hunter damage inside a window;no",
        "vampire_lord-raid_leader+3_master-1;5;10;A lord against a raid leader and three Masters;yes",
        "vampire_lord-raid_leader+3_master-1;0;10;A lord against a raid leader and three Masters;no",
        "player-adult-player-hunter-1;5;10;Two player-like fighters of the same tier, seconds;yes",
        "vampire_lord-player-master-1;5;10;A lord against a player-like Master, seconds;no"
      })
  void bands(
      final String key,
      final int vampireWins,
      final int of,
      final String measure,
      final String verdict) {
    final Matchup matchup = Matchup.chosen(key).get(0);
    final MatchupRow row = MatchupRow.of(matchup, rounds(key, vampireWins, of));
    final List<PassRule.Check> checks = PassRule.checks(List.of(row), List.of());
    assertEquals(verdict, check(checks, measure, key).orElseThrow().verdict());
  }

  @ParameterizedTest(name = "same-tier shares {0} spread {1}: {2}")
  @CsvSource(
      delimiter = ';',
      value = {"6,6,6,6;0.0;yes", "5,6,7,6;0.2;no", "6,6,6;0.0;too few"})
  void spread(final String wins, final double spread, final String verdict) {
    final List<MatchupRow> rows = new ArrayList<>();
    final String[] each = wins.split(",");
    for (int tier = 0; tier < each.length; tier++) {
      final String key = Tier.name(Tier.stage(tier)) + "-" + Tier.name(Tier.rank(tier)) + "-1";
      rows.add(
          MatchupRow.of(Matchup.chosen(key).get(0), rounds(key, Integer.parseInt(each[tier]), 10)));
    }
    final PassRule.Check check =
        check(
                PassRule.checks(rows, List.of()),
                "Same-tier duel share across the four tiers",
                "all tiers")
            .orElseThrow();
    assertEquals(spread, check.value(), 1e-9);
    assertEquals(verdict, check.verdict());
  }

  @ParameterizedTest(name = "a {0} split of {1} rounds off by {2} is {3}")
  @CsvSource({
    "hunter kit nightborn:stake, 40, 0.05, yes",
    "hunter kit nightborn:stake, 40, 0.15, no",
    "hunter paths nightborn:slayer, 10, 0.05, too few",
    "vampire bloodlines nightborn:noble, 40, 0.3, none"
  })
  void splits(final String split, final int rounds, final double offBy, final String verdict) {
    final String key = "adult-hunter-1";
    final MatchupRow row = MatchupRow.of(Matchup.chosen(key).get(0), rounds(key, 5, 10));
    final int wins = (int) Math.round((0.5 + offBy) * rounds);
    final SplitRows.Row splitRow = new SplitRows.Row(key, split, rounds, wins, rounds, 30.0, 0.5);
    final List<PassRule.Check> checks = PassRule.checks(List.of(row), List.of(splitRow));
    assertEquals(
        verdict,
        check(checks, "Any kit or pair of paths in a same-tier duel", key + ", " + split)
            .map(PassRule.Check::verdict)
            .orElse("none"));
  }

  @ParameterizedTest(name = "matchup {0} with no rounds is not judged")
  @CsvSource({"adult-hunter-1"})
  void empty(final String key) {
    final MatchupRow row = MatchupRow.of(Matchup.chosen(key).get(0), List.of());
    assertEquals(
        "none",
        PassRule.checks(List.of(row), List.of()).stream()
            .filter(check -> check.subject().equals(key))
            .map(PassRule.Check::verdict)
            .findFirst()
            .orElse("none"));
  }

  @ParameterizedTest(name = "{0} has no row of: {1}")
  @CsvSource(
      delimiter = ';',
      value = {
        "vampire_lord-player-master-1;Player-like fighter against an NPC of its tier, share",
        "vampire_lord-player-master-1;Player-like fighter against an NPC of its tier, seconds",
        "player-adult-player-hunter-1;Player-like fighter against an NPC of its tier, share",
        "adult-hunter-1;A lord against a raid leader and three Masters"
      })
  void leftOut(final String key, final String measure) {
    final Matchup matchup = Matchup.chosen(key).get(0);
    final MatchupRow row = MatchupRow.of(matchup, rounds(key, 5, 10));
    assertEquals(Optional.empty(), check(PassRule.checks(List.of(row), List.of()), measure, key));
  }
}
