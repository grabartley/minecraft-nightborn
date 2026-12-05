package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CastRulesTest {

  @ParameterizedTest(name = "casts {0}, refused {1}, busy {2}, cooling {3}: {4}")
  @CsvSource({
    "true, false, false, false, START",
    "true, true, false, false, REFUSE",
    "true, false, true, false, REFUSE",
    "true, false, false, true, REFUSE",
    "false, false, false, false, NOT_A_CAST",
    "false, true, true, true, NOT_A_CAST"
  })
  @DisplayName("a cast starts only from the long form, free, unheld and off its cooldown")
  void start(
      final boolean casts,
      final boolean refused,
      final boolean busy,
      final boolean cooling,
      final CastRules.Start expected) {
    assertEquals(expected, CastRules.start(casts, refused, busy, cooling));
  }

  @ParameterizedTest(name = "started {0}, now {1}, wind-up {2}: {3}")
  @CsvSource({"100, 119, 20, false", "100, 120, 20, true", "100, 130, 20, true"})
  @DisplayName("the chain flies once the wind-up has run its ticks")
  void released(final long started, final long now, final int windup, final boolean released) {
    assertEquals(released, CastRules.released(started, now, windup));
  }

  @ParameterizedTest(name = "travelled {0} of {1}: {2}")
  @CsvSource({"11.9, 12.0, false", "12.0, 12.0, true", "13.5, 12.0, true"})
  @DisplayName("a cast that has flown its reach falls short")
  void spent(final double travelled, final double reach, final boolean spent) {
    assertEquals(spent, CastRules.spent(travelled, reach));
  }

  @ParameterizedTest(name = "casts {0}, cooling {1}: {2}")
  @CsvSource({"true, true, false", "true, false, true", "false, true, true", "false, false, true"})
  @DisplayName("a cast weapon cannot be shaken loose again while it is cooling down")
  void opensLong(final boolean casts, final boolean cooling, final boolean opens) {
    assertEquals(opens, CastRules.opensLong(casts, cooling));
  }

  @ParameterizedTest(name = "casts {0}, in reach {1}, casting {2}, cooling {3}: {4}")
  @CsvSource({
    "true, true, false, false, true",
    "true, false, false, false, false",
    "true, true, true, false, false",
    "true, true, false, true, false",
    "false, true, false, false, false"
  })
  @DisplayName("a mob's blow becomes a cast only within its blow's reach and sight, free and ready")
  void castsInsteadOfBlow(
      final boolean casts,
      final boolean inReach,
      final boolean casting,
      final boolean cooling,
      final boolean expected) {
    assertEquals(expected, CastRules.castsInsteadOfBlow(casts, inReach, casting, cooling));
  }

  @ParameterizedTest(name = "vampire {0}, touches {1}: {2}")
  @CsvSource({
    "true, true, BIND",
    "true, false, PLAIN",
    "false, true, PLAIN",
    "false, false, PLAIN"
  })
  @DisplayName("the chain binds a vampire it may touch, and only hurts the rest")
  void hit(final boolean vampire, final boolean touches, final CastRules.Hit expected) {
    assertEquals(expected, CastRules.hit(vampire, touches));
  }
}
