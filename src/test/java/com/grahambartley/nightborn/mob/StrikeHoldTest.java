package com.grahambartley.nightborn.mob;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StrikeHoldTest {

  private static final int LENGTH = 10;
  private static final int SWING_TICKS = 6;

  private static StrikeHold after(final int ticks, final int secondSwingAt) {
    final StrikeHold hold = new StrikeHold(LENGTH);
    for (int tick = 0; tick < ticks; tick++) {
      final int sinceSwing =
          secondSwingAt >= 0 && tick >= secondSwingAt ? tick - secondSwingAt : tick;
      hold.tick(sinceSwing < SWING_TICKS, sinceSwing < SWING_TICKS ? sinceSwing : 0);
    }
    return hold;
  }

  @ParameterizedTest(name = "{0} ticks after a swing, second swing at {1}: striking {2}")
  @CsvSource({
    "0, -1, false",
    "1, -1, true",
    "6, -1, true",
    "7, -1, true",
    "10, -1, true",
    "11, -1, false",
    "40, -1, false",
    "25, 20, true",
    "30, 20, true",
    "31, 20, false",
    "14, 8, true",
    "18, 8, true",
    "19, 8, false"
  })
  void holdsTheStrikeForItsWholeClip(
      final int ticks, final int secondSwingAt, final boolean striking) {
    assertEquals(striking, after(ticks, secondSwingAt).striking());
  }

  @ParameterizedTest(name = "never swung, {0} ticks: not striking")
  @CsvSource({"1", "10", "100"})
  void staysDownWithoutASwing(final int ticks) {
    final StrikeHold hold = new StrikeHold(LENGTH);
    for (int tick = 0; tick < ticks; tick++) {
      hold.tick(false, 0);
    }
    assertEquals(false, hold.striking());
  }
}
