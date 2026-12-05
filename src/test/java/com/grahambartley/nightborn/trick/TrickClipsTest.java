package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TrickClipsTest {

  @ParameterizedTest(name = "to {0}, strike {1}, right {2}: {3}")
  @CsvSource({
    "LONG, false, true, saw_blade_open_right",
    "SHORT, false, true, saw_blade_close_right",
    "LONG, true, false, saw_blade_strike_open_left",
    "SHORT, true, true, saw_blade_strike_close_right"
  })
  @DisplayName("a change plays open or close, as a strike when it is one, on the weapon arm")
  void change(final TrickForm to, final boolean strike, final boolean right, final String clip) {
    assertEquals(clip, TrickClips.change("saw_blade", to, strike, right));
  }

  @ParameterizedTest(name = "{0}, right {1}: {2}")
  @CsvSource({
    "SHORT, true, saw_blade_short_strike_right",
    "LONG, true, saw_blade_long_sweep_right",
    "SHORT, false, saw_blade_short_strike_left",
    "LONG, false, saw_blade_long_sweep_left"
  })
  @DisplayName("a swing plays the form's own blow")
  void swing(final TrickForm form, final boolean right, final String clip) {
    assertEquals(clip, TrickClips.swing("saw_blade", form, right));
  }
}
