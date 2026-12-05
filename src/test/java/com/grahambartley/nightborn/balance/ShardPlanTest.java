package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ShardPlanTest {

  @ParameterizedTest(name = "{0} rounds over {1} shards")
  @CsvSource({"300, 1", "300, 2", "300, 4", "300, 10", "20, 10", "7, 3", "1, 5"})
  @DisplayName("every matchup runs exactly its rounds across all shards")
  void everyRoundOnce(final int rounds, final int shards) {
    final Map<String, Integer> total = new HashMap<>();
    for (int shard = 0; shard < shards; shard++) {
      ShardPlan.slots(Matchup.ALL, rounds, shards, shard)
          .forEach(slot -> total.merge(slot.matchup().key(), slot.rounds(), Integer::sum));
    }
    Matchup.ALL.forEach(matchup -> assertEquals(rounds, total.get(matchup.key()), matchup.key()));
  }

  @ParameterizedTest(name = "{0} rounds over {1} shards, arenas of at most {2}")
  @CsvSource({"300, 1, 3", "300, 10, 3", "35, 1, 3", "20, 3, 3"})
  @DisplayName("no arena runs more than its share of rounds, and none runs none")
  void arenaSize(final int rounds, final int shards, final int most) {
    for (int shard = 0; shard < shards; shard++) {
      ShardPlan.slots(Matchup.ALL, rounds, shards, shard)
          .forEach(slot -> assertTrue(slot.rounds() >= 1 && slot.rounds() <= most));
    }
  }

  @ParameterizedTest(name = "{0} rounds over {1} shards")
  @CsvSource({"100, 10", "300, 8", "20, 10", "7, 3", "1, 5"})
  @DisplayName("every shard fights about the same number of rounds of every size")
  void evenShards(final int rounds, final int shards) {
    final int[] fighters = new int[shards];
    for (int shard = 0; shard < shards; shard++) {
      for (final ShardPlan.Slot slot : ShardPlan.slots(Matchup.ALL, rounds, shards, shard)) {
        fighters[shard] += slot.rounds() * slot.matchup().size();
      }
    }
    final int most = IntStream.of(fighters).max().orElseThrow();
    final int least = IntStream.of(fighters).min().orElseThrow();
    assertTrue(
        most - least <= 5, "fighter rounds per shard " + java.util.Arrays.toString(fighters));
  }

  @ParameterizedTest(name = "{0} split {1} ways, part {2} is {3}")
  @CsvSource({"300, 8, 0, 38", "300, 8, 3, 38", "300, 8, 4, 37", "20, 3, 2, 6", "1, 4, 1, 0"})
  void part(final int total, final int parts, final int index, final int expected) {
    assertEquals(expected, ShardPlan.part(total, parts, index));
  }
}
