package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BleedRunTest {

  static final UUID ONE = new UUID(0L, 1L);
  static final UUID TWO = new UUID(0L, 2L);

  @ParameterizedTest(name = "same {0}, {1} ticks on: {2} blows")
  @CsvSource({"true, 60, 2", "true, 120, 2", "true, 121, 1", "false, 10, 1"})
  @DisplayName("blows on one vampire count up only within the window")
  void counts(final boolean same, final long later, final int blows) {
    final BleedRun next = BleedRun.first(ONE, 1000L).next(same ? ONE : TWO, 1000L + later, 120);
    assertEquals(blows, next.blows());
  }

  @ParameterizedTest(name = "window {0}, {1} blows: opens {2}")
  @CsvSource({"true, 1, true", "false, 2, false", "false, 3, true", "false, 4, true"})
  @DisplayName("a window blow or the third blow in a row opens the wound")
  void opens(final boolean window, final int blows, final boolean opens) {
    assertEquals(opens, new BleedRun(ONE, blows, 0L).opens(window, 3));
  }
}
