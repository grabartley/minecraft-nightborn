package com.grahambartley.nightborn.mob.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CheckPaceTest {

  @ParameterizedTest(name = "at {0}: next at {1}")
  @CsvSource({"0, 10", "95, 105", "24000, 24010"})
  @DisplayName("a mob takes its next look at a fight half a second later")
  void next(final long now, final long next) {
    assertEquals(next, CheckPace.next(now));
  }
}
