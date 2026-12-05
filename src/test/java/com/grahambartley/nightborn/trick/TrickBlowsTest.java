package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TrickBlowsTest {

  @ParameterizedTest(name = "{0}: counts {1}, follows {2}")
  @CsvSource({
    "BLOW, true, true",
    "STRIKE, true, false",
    "SWEEP, false, false",
    "CAST, false, false"
  })
  @DisplayName(
      "a blow and a strike count toward a wound, and only a plain blow opens a strike and a sweep;"
          + " a cast does neither")
  void kinds(final TrickBlows.Kind kind, final boolean counts, final boolean follows) {
    assertEquals(counts, kind.counts());
    assertEquals(follows, kind.follows());
  }
}
