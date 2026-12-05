package com.grahambartley.nightborn.seeker;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class QuarriesTest {

  @ParameterizedTest(name = "veiled {0}, boss {1}, in sight {2} -> outlined {3}")
  @CsvSource({
    "false, false, false, true",
    "true, false, true, false",
    "false, true, true, true",
    "false, true, false, false",
    "true, true, true, false"
  })
  @DisplayName(
      "a quarry shows through walls unless veiled, and a boss only while the hunter can see it")
  void outlined(
      final boolean veiled, final boolean boss, final boolean inSight, final boolean shown) {
    assertEquals(shown, Quarries.outlined(veiled, boss, inSight));
  }

  @ParameterizedTest(name = "mark until {0} on target {1}, vampire {2}, now {3}: bonus {4}")
  @CsvSource({
    "100, true, true, 50, 10",
    "100, true, true, 100, 0",
    "100, false, true, 50, 0",
    "100, true, true, 0, 10",
    "100, true, false, 50, 0"
  })
  @DisplayName("a stagger lasts longer only on the hunter's own quarry while the mark lasts")
  void staggerBonus(
      final long until,
      final boolean onTarget,
      final boolean vampire,
      final long now,
      final int bonus) {
    final UUID quarry = new UUID(0L, 1L);
    final QuarryMark mark = new QuarryMark(quarry, until, 0.25, 0);
    assertEquals(
        bonus, Quarries.staggerBonus(mark, 10, onTarget ? quarry : new UUID(0L, 2L), vampire, now));
  }
}
