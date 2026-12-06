package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EnchantGuardTest {

  @ParameterizedTest(name = "sweeping edge {0}, never sweeps {1}: refused {2}")
  @CsvSource({
    "true, true, true",
    "true, false, false",
    "false, true, false",
    "false, false, false"
  })
  @DisplayName("only Sweeping Edge, and only on a blade that never sweeps, is refused")
  void refusesSweep(final boolean sweepingEdge, final boolean neverSweeps, final boolean refused) {
    assertEquals(refused, EnchantGuard.refusesSweep(sweepingEdge, neverSweeps));
  }

  @ParameterizedTest(name = "multishot {0}, single shot {1}: refused {2}")
  @CsvSource({
    "true, true, true",
    "true, false, false",
    "false, true, false",
    "false, false, false"
  })
  @DisplayName("only Multishot, and only on a bow that holds one bolt, is refused")
  void refusesMultishot(final boolean multishot, final boolean singleShot, final boolean refused) {
    assertEquals(refused, EnchantGuard.refusesMultishot(multishot, singleShot));
  }

  @ParameterizedTest(name = "piercing {0}, never pierces {1}: refused {2}")
  @CsvSource({
    "true, true, true",
    "true, false, false",
    "false, true, false",
    "false, false, false"
  })
  @DisplayName("only Piercing, and only on a gun that throws shot, is refused")
  void refusesPiercing(final boolean piercing, final boolean neverPierces, final boolean refused) {
    assertEquals(refused, EnchantGuard.refusesPiercing(piercing, neverPierces));
  }

  @ParameterizedTest(name = "refused {0}, trick {1}: {2}")
  @CsvSource({
    "true, true, true",
    "true, false, false",
    "false, true, false",
    "false, false, false"
  })
  @DisplayName("Sweeping Edge, Smite and Bane of Arthropods never go on a trick weapon")
  void refusesOnTrick(
      final boolean refusedEnchantment, final boolean trick, final boolean refused) {
    assertEquals(refused, EnchantGuard.refusesOnTrick(refusedEnchantment, trick));
  }
}
