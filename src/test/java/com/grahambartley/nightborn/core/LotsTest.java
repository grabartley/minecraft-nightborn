package com.grahambartley.nightborn.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.LongStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LotsTest {

  private static final Set<UUID> AMONG =
      Set.of(new UUID(1L, 1L), new UUID(2L, 5L), new UUID(9L, 3L), new UUID(4L, 9L));

  @ParameterizedTest(name = "round {0}")
  @CsvSource({"0", "1", "-7", "123456789"})
  @DisplayName("the lot falls on one member, whatever order they are asked in, and leads the order")
  void drawn(final long round) {
    final Optional<UUID> drawn = Lots.drawn(AMONG, round);
    assertTrue(drawn.isPresent() && AMONG.contains(drawn.get()));
    assertEquals(drawn, Lots.drawn(List.copyOf(AMONG).reversed(), round));
    final List<UUID> order = Lots.order(AMONG, round);
    assertEquals(AMONG.size(), Set.copyOf(order).size());
    assertEquals(drawn.get(), order.getFirst());
  }

  @ParameterizedTest(name = "round {0}")
  @CsvSource({"0", "3"})
  @DisplayName("nobody draws a lot from an empty group")
  void empty(final long round) {
    assertEquals(Optional.empty(), Lots.drawn(Set.of(), round));
    assertEquals(List.of(), Lots.order(Set.of(), round));
  }

  @ParameterizedTest(name = "over {0} rounds: {1} different members")
  @CsvSource({"80, 4", "1, 1"})
  @DisplayName("the lot passes between members over the rounds")
  void rotates(final int rounds, final long distinct) {
    assertEquals(
        distinct,
        LongStream.range(0, rounds).mapToObj(round -> Lots.drawn(AMONG, round)).distinct().count());
  }
}
