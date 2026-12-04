package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StallClockTest {

  @ParameterizedTest(name = "rounds done each tick {0}: idle {1}")
  @CsvSource({"0, 1", "0 0 0, 3", "0 1, 0", "0 0 1 1, 1", "3 3 3 4, 0", "1 2 3 3 3, 2"})
  @DisplayName("idle ticks count up while no round finishes and reset when one does")
  void tick(final String doneEachTick, final long idle) {
    final StallClock clock = new StallClock();
    final long[] last = {0};
    Arrays.stream(doneEachTick.split(" "))
        .mapToInt(Integer::parseInt)
        .forEach(done -> last[0] = clock.tick(done));
    assertEquals(idle, last[0]);
  }
}
