package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GuildThreatTest {

  private static final int MEMORY = 100;
  private static final double NEAR = 12.0;

  @ParameterizedTest(
      name =
          "{0}: player {1}, guild {2}, left alone {3}, ally''s pet {4}, targets ally {5},"
              + " hurt ally {6} ticks ago, hostile {7}, sworn player {8} away -> {9}")
  @CsvSource({
    "a bat after a sworn player, false, false, false, false, true, 2147483647, false, Infinity,"
        + " ATTACKING",
    "a wolf after a hunter, false, false, false, false, true, 2147483647, false, Infinity,"
        + " ATTACKING",
    "a monster that hurt an ally four seconds ago, false, false, false, false, false, 80, true,"
        + " Infinity, ATTACKING",
    "a creature that hurt an ally five seconds ago, false, false, false, false, false, 100,"
        + " false, Infinity, ATTACKING",
    "a creature that hurt an ally six seconds ago, false, false, false, false, false, 120, false,"
        + " Infinity, NONE",
    "a monster 11 blocks from a sworn player, false, false, false, false, false, 2147483647,"
        + " true, 11, NEAR",
    "a monster 12 blocks from a sworn player, false, false, false, false, false, 2147483647,"
        + " true, 12, NEAR",
    "a monster 13 blocks from a sworn player, false, false, false, false, false, 2147483647,"
        + " true, 13, NONE",
    "a monster near a player who is not sworn, false, false, false, false, false, 2147483647,"
        + " true, Infinity, NONE",
    "a passive creature near a sworn player, false, false, false, false, false, 2147483647,"
        + " false, 3, NONE",
    "a monster near a sworn player that also hurt one, false, false, false, false, false, 10,"
        + " true, 3, ATTACKING",
    "a creeper after a sworn player, false, false, true, false, true, 0, true, 2, NONE",
    "a player striking a hunter, true, false, false, false, true, 0, false, 2, NONE",
    "a hunter mob, false, true, false, false, true, 0, true, 2, NONE",
    "an ally's tamed wolf, false, false, false, true, true, 0, false, 2, NONE"
  })
  @DisplayName(
      "a creature attacking an ally or a hostile one near a sworn player is a threat,"
          + " never a creeper, a player, the guild or an ally's pet")
  void kind(
      final String what,
      final boolean player,
      final boolean guild,
      final boolean leftAlone,
      final boolean ownedByAlly,
      final boolean targetsAlly,
      final int ticksSinceHurtAlly,
      final boolean hostile,
      final double swornPlayerDistance,
      final GuildThreat.Kind kind) {
    assertEquals(
        kind,
        new GuildThreat(
                player,
                guild,
                leftAlone,
                ownedByAlly,
                targetsAlly,
                ticksSinceHurtAlly,
                hostile,
                swornPlayerDistance)
            .kind(MEMORY, NEAR));
  }

  @ParameterizedTest(name = "remembers {0} ticks, hurt {1} ticks ago -> {2}")
  @CsvSource({"40, 2, ATTACKING", "40, 60, NONE", "0, 0, ATTACKING", "0, 1, NONE"})
  @DisplayName("how long a blow on an ally is remembered comes from data")
  void memory(final int memory, final int since, final GuildThreat.Kind kind) {
    assertEquals(
        kind,
        new GuildThreat(false, false, false, false, false, since, false, GuildThreat.NO_PLAYER)
            .kind(memory, NEAR));
  }

  @ParameterizedTest(name = "near within {0}, player {1} away -> {2}")
  @CsvSource({"6, 5, NEAR", "6, 7, NONE"})
  @DisplayName("how near a sworn player a hostile creature must be comes from data")
  void nearness(final double near, final double distance, final GuildThreat.Kind kind) {
    assertEquals(
        kind,
        new GuildThreat(false, false, false, false, false, GuildThreat.NEVER, true, distance)
            .kind(MEMORY, near));
  }

  @ParameterizedTest(name = "{0} at {1} against {2} at {3}: first comes first {4}")
  @CsvSource({
    "ATTACKING, 10, NEAR, 2, true",
    "NEAR, 2, ATTACKING, 10, false",
    "ATTACKING, 3, ATTACKING, 5, true",
    "ATTACKING, 5, ATTACKING, 3, false",
    "NEAR, 4, NEAR, 9, true",
    "NEAR, 9, NEAR, 4, false"
  })
  @DisplayName("one attacking an ally comes before one only near, and the nearest within each")
  void order(
      final GuildThreat.Kind first,
      final double firstDistance,
      final GuildThreat.Kind second,
      final double secondDistance,
      final boolean firstBefore) {
    assertEquals(firstBefore, GuildThreat.order(first, firstDistance, second, secondDistance) < 0);
  }

  @ParameterizedTest(name = "{0} -> {1}")
  @CsvSource({"NONE, false", "NEAR, true", "ATTACKING, true"})
  @DisplayName("only a real threat counts")
  void any(final GuildThreat.Kind kind, final boolean any) {
    assertEquals(any, kind.any());
  }

  @ParameterizedTest(
      name = "player {0}, guild {1}, left alone {2}, pet {3}, targets ally {4} -> {5}")
  @CsvSource({
    "false, false, false, false, true, ATTACKING",
    "false, false, false, false, false, ",
    "true, false, false, false, true, NONE",
    "false, true, false, false, true, NONE",
    "false, false, true, false, true, NONE",
    "false, false, false, true, true, NONE"
  })
  @DisplayName("exclusions and a target on an ally settle the threat before the world is searched")
  void early(
      final boolean player,
      final boolean guild,
      final boolean leftAlone,
      final boolean ownedByAlly,
      final boolean targetsAlly,
      final GuildThreat.Kind kind) {
    assertEquals(
        Optional.ofNullable(kind),
        GuildThreat.early(player, guild, leftAlone, ownedByAlly, targetsAlly));
  }

  @ParameterizedTest(name = "by the target {0}, by allies {1} -> {2}")
  @CsvSource({
    "2147483647, '', 2147483647",
    "30, '', 30",
    "2147483647, '12', 12",
    "30, '12;90', 12",
    "5, '12;90', 5"
  })
  @DisplayName(
      "the latest blow on an ally counts, whether the target last struck an ally"
          + " or an ally last remembers the target striking it")
  void ticksSinceHurt(final int byTarget, final String byAllies, final int since) {
    assertEquals(
        since,
        GuildThreat.ticksSinceHurt(
            byTarget,
            byAllies.isEmpty()
                ? List.of()
                : Arrays.stream(byAllies.split(";")).map(Integer::valueOf).toList()));
  }

  @ParameterizedTest(name = "{0} -> {1}")
  @CsvSource({
    "'', Infinity",
    "'5 false true', 5",
    "'5 false false', Infinity",
    "'5 true true', Infinity",
    "'9 false true;4 false true', 4",
    "'9 false true;4 false false', 9",
    "'9 false true;4 true true', 9"
  })
  @DisplayName("only a sworn player the hunter can see and who is not spectating counts as near")
  void nearestSwornPlayer(final String witnesses, final double nearest) {
    assertEquals(
        nearest,
        GuildThreat.nearestSwornPlayer(
            witnesses.isEmpty()
                ? List.of()
                : Arrays.stream(witnesses.split(";"))
                    .map(line -> line.split(" "))
                    .map(
                        parts ->
                            new GuildThreat.Witness(
                                Double.parseDouble(parts[0]),
                                Boolean.parseBoolean(parts[1]),
                                Boolean.parseBoolean(parts[2])))
                    .toList()));
  }

  @ParameterizedTest(name = "monster {0}, neutral {1}, angry {2} -> hostile {3}")
  @CsvSource({
    "true, false, false, true",
    "true, true, true, true",
    "true, true, false, false",
    "false, false, false, false",
    "false, true, true, false"
  })
  @DisplayName("a neutral monster, such as an enderman, counts as hostile only once it is angry")
  void hostile(
      final boolean monster, final boolean angerable, final boolean angry, final boolean hostile) {
    assertEquals(hostile, GuildThreat.hostile(monster, angerable, angry));
  }
}
