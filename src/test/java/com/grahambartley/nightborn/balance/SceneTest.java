package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SceneTest {

  @ParameterizedTest(name = "{0} runs at {1} with vampires {2} ticks late")
  @CsvSource({
    "OPEN, 18000, 0, open",
    "PREPARED, 18000, 600, prepared",
    "HOUSE, 18000, 0, house",
    "SUNLIGHT, 6000, 0, sunlight"
  })
  void rules(final Scene scene, final int time, final int delay, final String label) {
    assertEquals(time, scene.timeOfDay());
    assertEquals(delay, scene.vampireDelayTicks());
    assertEquals(label, scene.label());
  }
}
