package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HeadlessRulesTest {

  @ParameterizedTest(name = "lost {0}: headless {1}")
  @CsvSource({"'', false", "RIGHT_ARM, false", "HEAD, true", "HEAD LEFT_LEG, true"})
  @DisplayName("a body is headless only once its head is gone")
  void headless(final String lost, final boolean headless) {
    assertEquals(headless, HeadlessRules.headless(LimbLossesTest.body(lost)));
  }

  @ParameterizedTest(name = "beheaded {0}, {1}%: {2}")
  @CsvSource({"false, 200, 1.0", "true, 200, 2.0", "true, 100, 1.0", "true, 350, 3.5"})
  @DisplayName("only a beheading stretches the downed time, by the set share")
  void downedShare(final boolean beheaded, final int percent, final double share) {
    assertEquals(share, HeadlessRules.downedShare(beheaded, percent), 1.0E-9);
  }

  @ParameterizedTest(name = "{0} blocks away, range {1}, quiet {2}, struck by it {3}: hears {4}")
  @CsvSource({
    "3, 8, false, false, true",
    "8, 8, false, false, true",
    "8.1, 8, false, false, false",
    "3, 8, true, false, false",
    "3, 8, true, true, true",
    "12, 8, false, true, false",
    "0, 1, true, false, false"
  })
  @DisplayName("a headless body finds a target only by its sound or its blow, and only close by")
  void hears(
      final double distance,
      final int range,
      final boolean quiet,
      final boolean struck,
      final boolean hears) {
    assertEquals(hears, HeadlessRules.hears(distance * distance, range, quiet, struck));
  }

  @ParameterizedTest(name = "{0} blocks away, range {1}: overhears {2}")
  @CsvSource({"0, 32, true", "32, 32, true", "32.5, 32, false", "200, 32, false", "5, 4, false"})
  @DisplayName("a headless player's muffled chat carries only to those nearby")
  void overhears(final double distance, final int range, final boolean overhears) {
    assertEquals(overhears, HeadlessRules.overhears(distance * distance, range));
  }
}
