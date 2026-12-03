package com.grahambartley.nightborn.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class HeldSinceTest {

  static Stream<Arguments> cases() {
    return Stream.of(
        Arguments.of(Map.of(), Set.of(1), 50L, Map.of(1, 50L)),
        Arguments.of(Map.of(1, 10L), Set.of(1), 50L, Map.of(1, 10L)),
        Arguments.of(Map.of(1, 10L, 2, 20L), Set.of(2), 50L, Map.of(2, 20L)),
        Arguments.of(Map.of(1, 10L), Set.of(1, 3), 50L, Map.of(1, 10L, 3, 50L)),
        Arguments.of(Map.of(1, 10L), Set.of(), 50L, Map.of()));
  }

  @ParameterizedTest(name = "{0}, now held {1} at {2}: {3}")
  @MethodSource("cases")
  @DisplayName("a victim keeps the tick it was first seen held, and is forgotten once let go")
  void next(
      final Map<Integer, Long> before,
      final Set<Integer> held,
      final long now,
      final Map<Integer, Long> after) {
    assertEquals(after, HeldSince.next(before, held, now));
  }
}
