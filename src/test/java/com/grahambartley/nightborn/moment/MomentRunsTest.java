package com.grahambartley.nightborn.moment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.entity.EquipmentSlot;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MomentRunsTest {

  @ParameterizedTest(name = "landed {0} times")
  @CsvSource({"1", "2", "5"})
  @DisplayName("a moment lands once, however often it is told to")
  void landsOnce(final int times) {
    final AtomicInteger landed = new AtomicInteger();
    final MomentRuns.Run run =
        new MomentRuns().begin(UUID.randomUUID(), null, landed::incrementAndGet);
    for (int i = 0; i < times; i++) {
      run.land();
    }
    assertEquals(1, landed.get());
  }

  @ParameterizedTest(name = "ended {0}")
  @CsvSource({"true", "false"})
  @DisplayName("a run is found until it ends, and does not land on its own")
  void beginAndEnd(final boolean ended) {
    final MomentRuns runs = new MomentRuns();
    final UUID subject = UUID.randomUUID();
    final AtomicInteger first = new AtomicInteger();
    runs.begin(subject, null, first::incrementAndGet);
    assertEquals(0, first.get());
    if (ended) {
      assertTrue(runs.end(subject).isPresent());
    }
    assertEquals(!ended, runs.of(subject).isPresent());
  }

  @ParameterizedTest(name = "{0} and {1}")
  @CsvSource({"MAINHAND, OFFHAND", "MAINHAND, MAINHAND"})
  @DisplayName("what the moment put in the officiant's hands is handed back once")
  void releaseOfficiant(final EquipmentSlot first, final EquipmentSlot second) {
    final MomentRuns.Run run = new MomentRuns().begin(UUID.randomUUID(), null, () -> {});
    run.equipped(first);
    run.equipped(second);
    assertFalse(run.lostOfficiant());
    assertEquals(EnumSet.of(first, second), run.releaseOfficiant());
    assertEquals(Set.of(), run.releaseOfficiant());
    assertTrue(run.officiant().isEmpty());
  }

  @ParameterizedTest(name = "lit {0}")
  @CsvSource({"true", "false"})
  @DisplayName("a run's eyes stay dark until a beat lights them")
  void eyes(final boolean lit) {
    final MomentRuns.Run run = new MomentRuns().begin(UUID.randomUUID(), null, () -> {});
    if (lit) {
      run.lightEyes();
    }
    assertEquals(lit, run.eyesLit());
  }
}
