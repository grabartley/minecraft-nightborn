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
}
