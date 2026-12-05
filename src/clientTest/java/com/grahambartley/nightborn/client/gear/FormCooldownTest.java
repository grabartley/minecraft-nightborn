package com.grahambartley.nightborn.client.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.trick.TrickForm;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FormCooldownTest {

  @ParameterizedTest(name = "same item {0}, {1} to {2}: {3}")
  @CsvSource({
    "true, SHORT, LONG, true",
    "true, LONG, SHORT, true",
    "true, SHORT, SHORT, false",
    "false, SHORT, LONG, false",
    "true, , LONG, false",
    "true, LONG, , false"
  })
  @DisplayName(
      "the held weapon's pace restarts when the same weapon changes form, and vanilla handles a"
          + " swap")
  void resets(
      final boolean same, final TrickForm before, final TrickForm now, final boolean resets) {
    assertEquals(resets, FormCooldown.resets(same, before, now));
  }
}
