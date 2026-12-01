package com.grahambartley.nightborn.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RigArmorSpanTest {

  @ParameterizedTest(name = "below the joint {0}, anchor {1} tall, piece {2} tall -> {3}")
  @CsvSource({
    "false, 12, 12, WHOLE",
    "true, 12, 12, WHOLE",
    "false, 6, 12, UPPER",
    "true, 6, 12, LOWER",
    "false, 11.995, 12, WHOLE",
    "false, 8, 8, WHOLE"
  })
  @DisplayName("an anchor as tall as its piece wears all of it, and a shorter one wears its half")
  void of(final boolean below, final double anchor, final double piece, final RigArmorSpan span) {
    assertEquals(span, RigArmorSpan.of(below, anchor, piece));
    assertEquals(span != RigArmorSpan.WHOLE, span.split());
  }
}
