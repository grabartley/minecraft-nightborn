package com.grahambartley.nightborn.guild.build;

import static com.grahambartley.nightborn.guild.build.HunterBuildFixtures.NEEDS;
import static com.grahambartley.nightborn.guild.build.HunterBuildFixtures.id;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.rank.RankLadder;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class RankRollTest {

  private static final RankLadder LADDER = HunterBuildFixtures.ladder();

  @ParameterizedTest(name = "roll {0} -> rank {1}")
  @CsvSource({
    "0.0, 0",
    "0.49, 0",
    "0.5, 1",
    "0.84, 1",
    "0.85, 2",
    "0.96, 2",
    "0.97, 3",
    "0.9999, 3"
  })
  @DisplayName("ranks are rolled by their weights, most often the lowest")
  void rollsByWeight(final double roll, final int rank) {
    assertEquals(
        rank,
        RankRoll.rank(
            LADDER,
            Map.of(id("initiate"), 50, id("hunter"), 35, id("veteran"), 12, id("master"), 3),
            roll));
  }

  @ParameterizedTest(name = "roll {0} -> rank {1}")
  @CsvSource({"0.0, 2", "0.49, 2", "0.5, 3", "0.9999, 3"})
  @DisplayName("a rank with no weight is never rolled, and an unknown rank is ignored")
  void skipsUnweightedRanks(final double roll, final int rank) {
    assertEquals(
        rank,
        RankRoll.rank(LADDER, Map.of(id("veteran"), 1, id("master"), 1, id("baron"), 1000), roll));
  }

  @ParameterizedTest(name = "roll {0}")
  @CsvSource({"0.0", "0.5", "0.9999"})
  @DisplayName("with no weights at all every hunter is an Initiate")
  void noWeightsIsTheFirstRank(final double roll) {
    assertEquals(0, RankRoll.rank(LADDER, Map.of(), roll));
  }

  @ParameterizedTest(name = "rank {0}, roll {1} -> {2} points")
  @CsvSource({
    "0, 0.0, 0",
    "0, 0.9999, 4",
    "1, 0.0, 5",
    "1, 0.9999, 19",
    "2, 0.0, 20",
    "2, 0.5, 32",
    "2, 0.9999, 44",
    "3, 0.0, 45",
    "3, 0.9999, 55"
  })
  @DisplayName(
      "a hunter starts with the points of its rank and fewer than the next, or a spread past the"
          + " top")
  void pointsFitTheRank(final int rank, final double roll, final int points) {
    assertEquals(points, RankRoll.points(NEEDS, rank, 10, roll));
  }

  @ParameterizedTest(name = "raid odds {0}, roll {1} -> rank {2}")
  @CsvSource({"veteran, 0.0, 2", "master, 0.0, 3", "none, 0.0, 0", "none, 0.9999, 1"})
  @DisplayName("a raiding party's odds win over the build's own weights")
  void choosesOddsThenDefaults(final String raid, final double roll, final int rank) {
    assertEquals(
        rank,
        RankRoll.choose(
            LADDER,
            raid.equals("none") ? Map.of() : Map.of(id(raid), 1),
            Map.of(id("initiate"), 1, id("hunter"), 1),
            roll));
  }
}
