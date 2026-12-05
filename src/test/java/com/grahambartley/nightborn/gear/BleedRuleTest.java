package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BleedRuleTest {

  @ParameterizedTest(name = "{0} seconds, window {1}: {2} and {3} ticks")
  @CsvSource({"12, 6, 240, 120", "1, 1, 20, 20"})
  @DisplayName("seconds in data turn into ticks")
  void ticks(final int seconds, final int window, final int bleedTicks, final int windowTicks) {
    final BleedRule rule = new BleedRule(seconds, 3, window);
    assertEquals(bleedTicks, rule.bleedTicks());
    assertEquals(windowTicks, rule.blowWindowTicks());
  }
}
