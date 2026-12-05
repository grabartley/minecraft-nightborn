package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LandedTest {

  @ParameterizedTest(name = "at {0}, spent {1}")
  @CsvSource({"100, false", "100, true", "0, false"})
  @DisplayName("spending a landed blow keeps when and whom it hit, and marks it spent")
  void spend(final long at, final boolean spent) {
    final UUID victim = UUID.nameUUIDFromBytes(Long.toString(at).getBytes());
    assertEquals(new Landed(at, victim, true), new Landed(at, victim, spent).spend());
  }

  @ParameterizedTest(name = "newer blow {0}: given back {1}")
  @CsvSource({"false, true", "true, false"})
  @DisplayName("a cancelled change gives its blow back, unless a newer blow has landed since")
  void givenBack(final boolean newer, final boolean back) {
    final Landed claimed = new Landed(100, UUID.nameUUIDFromBytes(new byte[] {1}), false);
    final Landed now =
        newer ? new Landed(104, UUID.nameUUIDFromBytes(new byte[] {2}), false) : claimed.spend();
    assertEquals(back ? claimed : now, now.givenBack(claimed));
  }
}
