package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MatchupTest {

  @ParameterizedTest(name = "row {0} is {1}")
  @CsvSource({
    "0, fledgling-initiate-1",
    "2, fledgling-initiate-5",
    "11, ancient-master-5",
    "12, vampire_lord-guild_master-1",
    "13, vampire_lord-raid_leader+3_master-1",
    "14, vampire_lord-player-master-1",
    "15, ancient-raid_leader-1",
    "16, mixed-mixed-5",
    "17, fledgling-initiate-1-prepared",
    "25, fledgling-initiate-1-house",
    "40, ancient-master-3-sunlight",
    "41, fledgling-hunter-1",
    "47, ancient-initiate-1",
    "48, fledgling-master-1",
    "49, player-fledgling-initiate-1",
    "50, fledgling-player-initiate-1",
    "56, ancient-player-master-1",
    "57, player-fledgling-player-initiate-1",
    "60, player-ancient-player-master-1"
  })
  void rows(final int index, final String key) {
    assertEquals(61, Matchup.ALL.size());
    assertEquals(key, Matchup.ALL.get(index).key());
  }

  @ParameterizedTest(name = "{0} has tier gap {1}, same tier {2}, cross tier {3}, player side {4}")
  @CsvSource({
    "adult-hunter-1, 0, true, false, ''",
    "adult-initiate-1, 1, false, true, ''",
    "fledgling-master-1, -3, false, true, ''",
    "player-elder-veteran-1, 0, true, false, VAMPIRES",
    "elder-player-veteran-1, 0, true, false, HUNTERS",
    "vampire_lord-guild_master-1, 99, false, false, ''",
    "vampire_lord-raid_leader+3_master-1, 99, false, false, ''",
    "vampire_lord-player-master-1, 99, false, false, HUNTERS",
    "ancient-raid_leader-1, 99, false, false, ''",
    "player-adult-player-hunter-1, 0, true, false, ''"
  })
  void classes(
      final String key,
      final int gap,
      final boolean sameTier,
      final boolean crossTier,
      final String playerSide) {
    final Matchup matchup = Matchup.chosen(key).get(0);
    assertEquals(gap, matchup.tierGap().orElse(99));
    assertEquals(sameTier, matchup.sameTier());
    assertEquals(crossTier, matchup.crossTier());
    assertEquals(playerSide, matchup.playerSide().map(Side::name).orElse(""));
  }

  @ParameterizedTest(name = "{0} is a same-tier NPC fight in {1} at size {2}: {3}")
  @CsvSource({
    "adult-hunter-3, OPEN, 3, true",
    "adult-hunter-3, OPEN, 1, false",
    "adult-hunter-1-house, HOUSE, 1, true",
    "adult-hunter-1-house, OPEN, 1, false",
    "player-adult-hunter-1, OPEN, 1, false"
  })
  void sameTierNpc(final String key, final Scene scene, final int size, final boolean want) {
    assertEquals(want, Matchup.chosen(key).get(0).sameTierNpc(scene, size));
  }

  @ParameterizedTest(name = "choosing ''{0}'' runs {1}")
  @CsvSource(
      delimiter = ';',
      value = {
        "'';61",
        "adult-hunter-3;adult-hunter-3",
        "mixed-mixed-5,elder-veteran-1;elder-veteran-1,mixed-mixed-5",
        "no-such-row;''"
      })
  void chosen(final String keys, final String expected) {
    final List<Matchup> chosen = Matchup.chosen(keys);
    if (expected.matches("\\d+")) {
      assertEquals(Integer.parseInt(expected), chosen.size());
    } else {
      assertEquals(expected, String.join(",", chosen.stream().map(Matchup::key).toList()));
    }
  }

  @ParameterizedTest(name = "{0} is a duel between two player-like fighters: {1}")
  @CsvSource({
    "player-adult-player-hunter-1, true",
    "player-adult-hunter-1, false",
    "adult-player-hunter-1, false",
    "adult-hunter-1, false"
  })
  void playerDuel(final String key, final boolean want) {
    assertEquals(want, Matchup.chosen(key).get(0).playerDuel());
  }

  @ParameterizedTest(name = "{0}: a lord against a raid {1}, against a player {2}")
  @CsvSource({
    "vampire_lord-raid_leader+3_master-1, true, false",
    "vampire_lord-player-master-1, false, true",
    "vampire_lord-guild_master-1, false, false",
    "ancient-raid_leader-1, false, false",
    "ancient-player-master-1, false, false"
  })
  void lordRows(final String key, final boolean raid, final boolean player) {
    final Matchup matchup = Matchup.chosen(key).get(0);
    assertEquals(raid, matchup.lordAgainstARaid());
    assertEquals(player, matchup.lordAgainstAPlayer());
  }
}
