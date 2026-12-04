package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StrayShotsTest {

  private static final UUID HUNTER = UUID.fromString("00000000-0000-0000-0000-000000000001");
  private static final UUID VAMPIRE = UUID.fromString("00000000-0000-0000-0000-000000000002");
  private static final UUID ELSEWHERE = UUID.fromString("00000000-0000-0000-0000-000000000003");

  @ParameterizedTest(name = "owner {0}: swept {1}")
  @CsvSource({
    "00000000-0000-0000-0000-000000000001, true",
    "00000000-0000-0000-0000-000000000002, true",
    "00000000-0000-0000-0000-000000000003, false",
    ", false"
  })
  @DisplayName("a round clears every shot its own fighters fired, wherever it landed, and no other")
  void fromRound(final UUID owner, final boolean swept) {
    assertEquals(swept, StrayShots.fromRound(owner, Set.of(HUNTER, VAMPIRE)));
  }

  @ParameterizedTest(name = "an empty round sweeps nothing: {0}")
  @CsvSource({"00000000-0000-0000-0000-000000000003"})
  @DisplayName("a round with no fighters clears nothing")
  void emptyRound(final UUID owner) {
    assertEquals(false, StrayShots.fromRound(owner, Set.of()));
    assertEquals(false, StrayShots.fromRound(ELSEWHERE, Set.of()));
  }
}
