package com.grahambartley.nightborn.client.anim;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SwingStartTest {

  @ParameterizedTest(name = "before ({0}, {1}), now ({2}, {3}): {4}")
  @CsvSource({
    "false, 0, true, 0, true",
    "true, 3, true, 4, false",
    "true, 5, true, 0, true",
    "true, 3, false, 0, false",
    "false, 0, false, 0, false"
  })
  @DisplayName("a swing starts when the hand begins swinging or a new swing restarts it")
  void started(
      final boolean wasSwinging,
      final int wasTicks,
      final boolean swinging,
      final int ticks,
      final boolean started) {
    final SwingStart start = new SwingStart();
    start.started(wasSwinging, wasTicks);
    assertEquals(started, start.started(swinging, ticks));
  }
}
