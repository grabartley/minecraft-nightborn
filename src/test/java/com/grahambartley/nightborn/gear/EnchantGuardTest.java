package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EnchantGuardTest {

  @ParameterizedTest(
      name = "sweeping edge {0}, never sweeps {1}, multishot {2}, single shot {3}: refused {4}")
  @CsvSource({
    "true, true, false, false, true",
    "true, false, false, false, false",
    "false, true, false, false, false",
    "false, false, true, true, true",
    "false, false, true, false, false",
    "false, false, false, true, false",
    "true, false, false, true, false",
    "false, true, true, false, false",
    "false, false, false, false, false"
  })
  @DisplayName(
      "Sweeping Edge on a blade that never sweeps and Multishot on a single-shot bow are refused")
  void refuses(
      final boolean sweepingEdge,
      final boolean neverSweeps,
      final boolean multishot,
      final boolean singleShot,
      final boolean refused) {
    assertEquals(refused, EnchantGuard.refuses(sweepingEdge, neverSweeps, multishot, singleShot));
  }
}
