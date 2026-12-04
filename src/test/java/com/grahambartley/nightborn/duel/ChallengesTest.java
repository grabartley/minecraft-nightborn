package com.grahambartley.nightborn.duel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mojang.serialization.JsonOps;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class ChallengesTest {

  static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-000000000001");
  static final UUID NPC = UUID.fromString("00000000-0000-0000-0000-000000000002");

  static Stream<Arguments> challenges() {
    return Stream.of(
        Arguments.of(Challenges.NONE),
        Arguments.of(Challenges.NONE.declared(Challenge.declared(PLAYER, 3L))),
        Arguments.of(Challenges.NONE.lost(NPC, 19L).declared(Challenge.declared(PLAYER, -2L))));
  }

  @ParameterizedTest(name = "{index}")
  @MethodSource("challenges")
  @DisplayName("challenges survive a save and load whole")
  void roundTrip(final Challenges challenges) {
    assertEquals(
        challenges,
        Challenges.CODEC
            .parse(
                JsonOps.INSTANCE,
                Challenges.CODEC.encodeStart(JsonOps.INSTANCE, challenges).getOrThrow())
            .getOrThrow());
  }

  @ParameterizedTest(name = "barred until 18, night {0} -> {1}")
  @CsvSource({"10, true", "17, true", "18, false", "40, false"})
  @DisplayName("losing a challenge settles it and bars the loser for a while")
  void lost(final long night, final boolean barred) {
    final Challenges after =
        Challenges.NONE.declared(Challenge.declared(PLAYER, 9L)).lost(PLAYER, 18L);
    assertEquals(Optional.empty(), after.pending());
    assertEquals(barred, after.barred(PLAYER, night));
    assertEquals(false, after.barred(NPC, night));
  }

  @ParameterizedTest(name = "{index}")
  @MethodSource("challenges")
  @DisplayName("settling a challenge keeps the bars")
  void settled(final Challenges challenges) {
    assertEquals(Optional.empty(), challenges.settled().pending());
    assertEquals(challenges.barredUntil(), challenges.settled().barredUntil());
  }

  @ParameterizedTest(name = "night {0} -> bars left {1}")
  @CsvSource({"5, 2", "11, 1", "12, 1", "20, 0", "40, 0"})
  @DisplayName("a bar that has run out is dropped and the pending challenge kept")
  void pruned(final long night, final int left) {
    final Challenges pruned =
        Challenges.NONE
            .lost(NPC, 11L)
            .lost(PLAYER, 20L)
            .declared(Challenge.declared(PLAYER, 3L))
            .pruned(night);
    assertEquals(left, pruned.barredUntil().size());
    assertEquals(Optional.of(Challenge.declared(PLAYER, 3L)), pruned.pending());
  }
}
