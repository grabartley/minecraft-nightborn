package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CrucifixLoweringTest {

  @ParameterizedTest(name = "raised {0}, lowered {1}: {2}")
  @CsvSource({"true, false, RAISE_CRUCIFIX", "false, false, NONE", "false, true, LOWER_CRUCIFIX"})
  @DisplayName("a hunter shows the crucifix raised, lowering, or not at all")
  void firstTick(final boolean raised, final boolean lowered, final HunterAction shown) {
    assertEquals(shown, new CrucifixLowering().tick(raised, lowered));
  }

  @ParameterizedTest(name = "{0} ticks after lowering")
  @CsvSource({"8"})
  @DisplayName("the lowering clip plays for its own length and then stops")
  void lowersForItsClip(final int ticks) {
    final CrucifixLowering lowering = new CrucifixLowering();
    final List<HunterAction> shown = new ArrayList<>();
    shown.add(lowering.tick(false, true));
    for (int tick = 1; tick < ticks; tick++) {
      shown.add(lowering.tick(false, false));
    }
    final List<HunterAction> expected = new ArrayList<>();
    for (int tick = 0; tick < ticks; tick++) {
      expected.add(
          tick < HunterAction.LOWER_TICKS ? HunterAction.LOWER_CRUCIFIX : HunterAction.NONE);
    }
    assertEquals(expected, shown);
  }

  @ParameterizedTest(name = "interrupted by {0}")
  @CsvSource({"raise", "stop"})
  @DisplayName("raising again or putting it away cuts the lowering short")
  void cutShort(final String by) {
    final CrucifixLowering lowering = new CrucifixLowering();
    lowering.tick(false, true);
    if (by.equals("raise")) {
      assertEquals(HunterAction.RAISE_CRUCIFIX, lowering.tick(true, false));
    } else {
      lowering.stop();
    }
    assertEquals(HunterAction.NONE, lowering.tick(false, false));
  }
}
