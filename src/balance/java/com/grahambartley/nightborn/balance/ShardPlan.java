package com.grahambartley.nightborn.balance;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

public final class ShardPlan {

  public record Slot(Matchup matchup, int rounds) {}

  static final int ROUNDS_AN_ARENA = 3;

  private ShardPlan() {}

  public static List<Slot> slots(
      final List<Matchup> matchups, final int rounds, final int shards, final int shard) {
    final List<Slot> slots = new ArrayList<>();
    final int[][] shares = shares(matchups, rounds, shards);
    for (int i = 0; i < matchups.size(); i++) {
      final int share = shares[i][shard];
      final int arenas = (share + ROUNDS_AN_ARENA - 1) / ROUNDS_AN_ARENA;
      for (int arena = 0; arena < arenas; arena++) {
        slots.add(new Slot(matchups.get(i), part(share, arenas, arena)));
      }
    }
    return slots;
  }

  static int[][] shares(final List<Matchup> matchups, final int rounds, final int shards) {
    final int[][] shares = new int[matchups.size()][shards];
    final long[] load = new long[shards];
    final List<Integer> largestFirst =
        IntStream.range(0, matchups.size())
            .boxed()
            .sorted(Comparator.comparingInt(i -> -matchups.get(i).size()))
            .toList();
    for (final int i : largestFirst) {
      final int size = matchups.get(i).size();
      final List<Integer> lightest =
          IntStream.range(0, shards)
              .boxed()
              .sorted(Comparator.<Integer>comparingLong(shard -> load[shard]))
              .toList();
      for (int rank = 0; rank < shards; rank++) {
        final int shard = lightest.get(rank);
        shares[i][shard] = part(rounds, shards, rank);
        load[shard] += (long) shares[i][shard] * size;
      }
    }
    return shares;
  }

  static int part(final int total, final int parts, final int index) {
    return total / parts + (index < total % parts ? 1 : 0);
  }
}
