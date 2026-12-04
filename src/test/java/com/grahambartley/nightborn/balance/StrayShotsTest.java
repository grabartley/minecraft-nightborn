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

  @ParameterizedTest(name = "owner {0}, round of {1}: swept {2}")
  @CsvSource({
    "00000000-0000-0000-0000-000000000001, 2, true",
    "00000000-0000-0000-0000-000000000002, 2, true",
    "00000000-0000-0000-0000-000000000003, 2, false",
    ", 2, false",
    "00000000-0000-0000-0000-000000000001, 0, false",
    ", 0, false"
  })
  @DisplayName("a round clears every shot its own fighters fired, wherever it landed, and no other")
  void fromRound(final UUID owner, final int fighters, final boolean swept) {
    assertEquals(
        swept, StrayShots.fromRound(owner, fighters == 0 ? Set.of() : Set.of(HUNTER, VAMPIRE)));
  }
}
