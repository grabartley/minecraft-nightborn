package com.grahambartley.nightborn.client.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.trick.TrickForm;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FormCooldownTest {

  @ParameterizedTest(name = "same slot {0}, same item {1}, {2} to {3}: {4}")
  @CsvSource({
    "true, true, SHORT, LONG, true",
    "true, true, LONG, SHORT, true",
    "true, true, SHORT, SHORT, false",
    "true, false, SHORT, LONG, false",
    "false, true, SHORT, LONG, false",
    "true, true, , LONG, false",
    "true, true, LONG, , false"
  })
  @DisplayName(
      "the crosshair's charge restarts only when the weapon in the same slot changes form, as the"
          + " server's does")
  void resets(
      final boolean slot,
      final boolean same,
      final TrickForm before,
      final TrickForm now,
      final boolean resets) {
    assertEquals(resets, FormCooldown.resets(slot, same, before, now));
  }
}
