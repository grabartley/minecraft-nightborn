package com.grahambartley.nightborn.client.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.trick.TrickForm;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TrickFormOverlayTest {

  @ParameterizedTest(name = "trick {0}, {1}: {2}")
  @CsvSource({"true, LONG, true", "true, SHORT, false", "false, LONG, false"})
  @DisplayName("only a trick weapon in its long form is marked in its slot")
  void marked(final boolean trick, final TrickForm form, final boolean marked) {
    assertEquals(marked, TrickFormOverlay.marked(trick, form));
  }
}
