package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ReflexTest {

  @ParameterizedTest(name = "skill {0} with roll {1} acts after {2} ready ticks")
  @CsvSource({
    "70, 0.5, 1",
    "70, 0.69, 1",
    "70, 0.7, 11",
    "100, 0.99, 1",
    "0, 0.0, 11",
    "150, 0.99, 1",
    "-5, 0.0, 11"
  })
  void actsOnTimeOrLate(final int skill, final double roll, final int ticks) {
    final Reflex reflex = new Reflex(skill, () -> roll);
    int tick = 0;
    boolean acted = false;
    while (!acted) {
      tick++;
      acted = reflex.act("attack", true);
    }
    assertEquals(ticks, tick);
  }

  @ParameterizedTest(name = "a ready action that stops being ready is rolled again ({0})")
  @CsvSource({"0.9", "0.71"})
  void forgetsWhenNotReady(final double roll) {
    final Reflex reflex = new Reflex(70, () -> roll);
    assertEquals(false, reflex.act("power 0", true));
    assertEquals(false, reflex.act("power 0", false));
    assertEquals(false, reflex.act("power 0", true));
    assertEquals(false, reflex.act("attack", false));
  }

  @ParameterizedTest(name = "skill {0} is held as {1}")
  @CsvSource({"70, 70", "-1, 0", "101, 100"})
  void clamps(final int skill, final int held) {
    assertEquals(held, new Reflex(skill, () -> 0.0).skill());
  }
}
