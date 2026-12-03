package com.grahambartley.nightborn.feeding;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StruggleMeterTest {

  @ParameterizedTest(name = "{0} presses of {1}: fill {2}")
  @CsvSource({"1, 0.05, 0.05", "4, 0.1, 0.4", "8, 0.2, 1.0", "3, 0.0, 0.0", "2, -0.5, 0.0"})
  @DisplayName("presses fill the bar, never past full")
  void fills(final int presses, final float push, final float fill) {
    final StruggleMeter meter = new StruggleMeter();
    for (int i = 0; i < presses; i++) {
      meter.press(i, push, 20);
    }
    assertEquals(fill, meter.fill(), 1.0E-6F);
  }

  @ParameterizedTest(name = "most {0} a second: {1} of 12 counted")
  @CsvSource({"8, 8", "1, 1", "20, 12"})
  @DisplayName("presses past the most a second are not counted")
  void capsPresses(final int most, final int counted) {
    final StruggleMeter meter = new StruggleMeter();
    int taken = 0;
    for (int i = 0; i < 12; i++) {
      if (meter.press(i, 0.01F, most)) {
        taken++;
      }
    }
    assertEquals(counted, taken);
  }

  @Test
  @DisplayName("the count starts again each second")
  void windowResets() {
    final StruggleMeter meter = new StruggleMeter();
    assertTrue(meter.press(0, 0.1F, 1));
    assertFalse(meter.press(19, 0.1F, 1));
    assertTrue(meter.press(20, 0.1F, 1));
  }

  @ParameterizedTest(name = "fill {0}, grip {1} a tick for {2} ticks: {3}")
  @CsvSource({
    "1.0, 0.02, 1, 0.98",
    "0.5, 0.5, 1, 0.25",
    "1.0, 0.02, 20, 0.6676",
    "1.0, 2.0, 1, 0.0",
    "1.0, -1.0, 1, 1.0"
  })
  @DisplayName("the grip takes back a share of the bar each tick")
  void grips(final float start, final float grip, final int ticks, final float fill) {
    final StruggleMeter meter = new StruggleMeter();
    meter.press(0, start, 20);
    for (int i = 0; i < ticks; i++) {
      meter.grip(grip);
    }
    assertEquals(fill, meter.fill(), 1.0E-4F);
  }

  @ParameterizedTest(name = "fill {0}: {1}%")
  @CsvSource({"0.0, 0", "0.334, 33", "0.996, 100", "1.0, 100"})
  @DisplayName("the bar is shown in whole percent")
  void percent(final float fill, final int percent) {
    final StruggleMeter meter = new StruggleMeter();
    meter.press(0, fill, 20);
    assertEquals(percent, meter.percent());
  }
}
