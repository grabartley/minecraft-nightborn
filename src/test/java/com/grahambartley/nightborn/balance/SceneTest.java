package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SceneTest {

  @ParameterizedTest(name = "{0} runs at {1} with vampires {2} ticks late, at home {3}")
  @CsvSource({
    "OPEN, 18000, 0, false, open",
    "PREPARED, 18000, 600, false, prepared",
    "HOUSE, 18000, 0, true, house",
    "SUNLIGHT, 6000, 0, false, sunlight"
  })
  void rules(
      final Scene scene,
      final int time,
      final int delay,
      final boolean atHome,
      final String label) {
    assertEquals(time, scene.timeOfDay());
    assertEquals(delay, scene.vampireDelayTicks());
    assertEquals(atHome, scene.vampiresAtHome());
    assertEquals(label, scene.label());
  }
}
