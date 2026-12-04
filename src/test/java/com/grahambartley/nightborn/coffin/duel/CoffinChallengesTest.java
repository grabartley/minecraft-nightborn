package com.grahambartley.nightborn.coffin.duel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.duel.Challenge;
import com.grahambartley.nightborn.duel.Challenges;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.nbt.NbtCompound;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class CoffinChallengesTest {

  static final UUID ANNA = UUID.fromString("00000000-0000-0000-0000-000000000001");
  static final UUID BRAM = UUID.fromString("00000000-0000-0000-0000-000000000002");

  static Stream<Arguments> saved() {
    return Stream.of(
        Arguments.of(Map.of()),
        Arguments.of(Map.of(ANNA, Challenges.NONE.declared(Challenge.declared(BRAM, 4L)))),
        Arguments.of(
            Map.of(
                ANNA,
                Challenges.NONE.lost(BRAM, 12L),
                BRAM,
                Challenges.NONE.declared(Challenge.declared(ANNA, 7L)).lost(ANNA, 20L))));
  }

  @ParameterizedTest(name = "{index}")
  @MethodSource("saved")
  @DisplayName("every owner's challenges survive a save and load whole")
  void roundTrip(final Map<UUID, Challenges> byOwner) {
    final CoffinChallenges state = new CoffinChallenges();
    byOwner.forEach(state::put);
    final CoffinChallenges loaded =
        CoffinChallenges.fromNbt(state.writeNbt(new NbtCompound(), null), null);
    assertEquals(byOwner, loaded.all());
  }

  static Stream<Arguments> puts() {
    final Challenges pending = Challenges.NONE.declared(Challenge.declared(BRAM, 3L));
    return Stream.of(
        Arguments.of(pending, 1, false),
        Arguments.of(pending.settled(), 0, false),
        Arguments.of(pending.lost(BRAM, 11L), 1, true));
  }

  @ParameterizedTest(name = "{index}: kept {1}, barred {2}")
  @MethodSource("puts")
  @DisplayName("an owner with nothing pending and no bars is forgotten")
  void forgetsSettledOwners(final Challenges next, final int kept, final boolean barred) {
    final CoffinChallenges state = new CoffinChallenges();
    state.put(ANNA, Challenges.NONE.declared(Challenge.declared(BRAM, 3L)));
    state.put(ANNA, next);
    assertEquals(kept, state.all().size());
    assertEquals(barred, state.of(ANNA).barred(BRAM, 5L));
    assertEquals(Challenges.NONE, state.of(BRAM));
  }

  @Test
  @DisplayName("a save with no challenges in it loads empty")
  void loadsEmpty() {
    assertEquals(Map.of(), CoffinChallenges.fromNbt(new NbtCompound(), null).all());
  }

  @ParameterizedTest(name = "{index}")
  @MethodSource("saved")
  @DisplayName("a vampire who is no longer one is forgotten as owner and as challenger")
  void forget(final Map<UUID, Challenges> byOwner) {
    final CoffinChallenges state = new CoffinChallenges();
    byOwner.forEach(state::put);
    state.forget(ANNA);
    assertEquals(Challenges.NONE, state.of(ANNA));
    state.all().values().forEach(left -> assertEquals(false, left.barred(ANNA, 0L)));
    state
        .all()
        .values()
        .forEach(
            left ->
                assertEquals(
                    false,
                    left.pending()
                        .filter(pending -> pending.challenger().equals(ANNA))
                        .isPresent()));
  }
}
