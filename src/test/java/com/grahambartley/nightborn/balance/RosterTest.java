package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.balance.Roster.Kind;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class RosterTest {

  static Stream<Arguments> rosters() {
    return Stream.of(
        Arguments.of(
            Roster.of(Kind.VAMPIRE, "nightborn:adult"), "nightborn:adult", "adult", true, 1),
        Arguments.of(Roster.of(Kind.VAMPIRE), "mixed", "mixed", true, -1),
        Arguments.of(Roster.of(Kind.VAMPIRE_LORD), "vampire_lord", "vampire_lord", true, -1),
        Arguments.of(
            Roster.of(Kind.HUNTER, "nightborn:master"), "nightborn:master", "master", false, 3),
        Arguments.of(Roster.of(Kind.HUNTER), "mixed", "mixed", false, -1),
        Arguments.of(
            Roster.player(Kind.VAMPIRE, "nightborn:elder"),
            "player nightborn:elder",
            "player-elder",
            true,
            2),
        Arguments.of(
            Roster.player(Kind.HUNTER, "nightborn:initiate"),
            "player nightborn:initiate",
            "player-initiate",
            false,
            0),
        Arguments.of(Roster.of(Kind.GUILD_MASTER), "guild_master", "guild_master", false, -1),
        Arguments.of(Roster.of(Kind.RAID_LEADER), "raid_leader", "raid_leader", false, -1),
        Arguments.of(
            Roster.ledBy(Kind.HUNTER, "nightborn:master", 4),
            "raid_leader and 3 nightborn:master",
            "raid_leader+3_master",
            false,
            -1));
  }

  @ParameterizedTest(name = "{0} is labelled {1}, keyed {2}, a vampire {3}, tier {4}")
  @MethodSource("rosters")
  void label(
      final Roster roster,
      final String label,
      final String key,
      final boolean vampire,
      final int tier) {
    assertEquals(label, roster.label());
    assertEquals(key, roster.key());
    assertEquals(vampire, roster.vampire());
    assertEquals(tier, roster.tier().orElse(-1));
  }

  @ParameterizedTest(name = "{0} at matchup size {1}: {2} fighters")
  @MethodSource("sizes")
  void fieldsItsOwnCountOrTheMatchupSize(final Roster roster, final int size, final int fighters) {
    assertEquals(fighters, roster.size(size));
  }

  static Stream<Arguments> sizes() {
    return Stream.of(
        Arguments.of(Roster.of(Kind.HUNTER, "nightborn:master"), 3, 3),
        Arguments.of(Roster.of(Kind.VAMPIRE_LORD), 1, 1),
        Arguments.of(Roster.ledBy(Kind.HUNTER, "nightborn:master", 4), 1, 4));
  }

  @ParameterizedTest(name = "slot {1} of {0} is {2}")
  @MethodSource("slots")
  void leadsWithItsRaidLeader(final Roster roster, final int slot, final Roster fighter) {
    assertEquals(fighter, roster.at(slot));
  }

  static Stream<Arguments> slots() {
    final Roster party = Roster.ledBy(Kind.HUNTER, "nightborn:master", 4);
    final Roster masters = Roster.of(Kind.HUNTER, "nightborn:master");
    return Stream.of(
        Arguments.of(party, 0, Roster.of(Kind.RAID_LEADER)),
        Arguments.of(party, 1, party),
        Arguments.of(party, 3, party),
        Arguments.of(masters, 0, masters));
  }
}
