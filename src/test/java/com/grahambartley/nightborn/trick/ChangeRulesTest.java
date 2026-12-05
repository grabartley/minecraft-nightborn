package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ChangeRulesTest {

  @ParameterizedTest(name = "held {0}, downed {1}, reloading {2}: refused {3}")
  @CsvSource({
    "false, false, false, false",
    "true, false, false, true",
    "false, true, false, true",
    "false, false, true, true",
    "true, true, true, true"
  })
  @DisplayName("a change is refused only while held, downed or mid-reload")
  void refused(
      final boolean held, final boolean downed, final boolean reloading, final boolean refused) {
    assertEquals(refused, ChangeRules.refused(held, downed, reloading));
  }

  @ParameterizedTest(name = "trick {0}, refused {1}, busy {2}, swinging {3}: {4}")
  @CsvSource({
    "true, false, false, false, START",
    "true, false, false, true, REMEMBER",
    "false, false, false, false, REFUSE",
    "true, true, false, false, REFUSE",
    "true, false, true, false, REFUSE",
    "true, true, false, true, REFUSE"
  })
  @DisplayName("a press starts, waits out a swing, or clicks")
  void press(
      final boolean trick,
      final boolean refused,
      final boolean busy,
      final boolean swinging,
      final ChangeRules.Press outcome) {
    assertEquals(outcome, ChangeRules.press(trick, refused, busy, swinging));
  }

  @ParameterizedTest(name = "pressed {0}, now {1}, swinging {2}, refused {3}: {4}")
  @CsvSource({
    "100, 104, true, false, WAIT",
    "100, 104, false, false, START",
    "100, 110, false, false, START",
    "100, 111, true, false, REFUSE",
    "100, 111, false, false, REFUSE",
    "100, 102, false, true, REFUSE"
  })
  @DisplayName("a press made during a swing is kept 10 ticks, then clicks")
  void remembered(
      final long pressed,
      final long now,
      final boolean swinging,
      final boolean refused,
      final ChangeRules.Remembered outcome) {
    assertEquals(outcome, ChangeRules.remembered(pressed, now, 10, swinging, refused));
  }

  @ParameterizedTest(name = "started {0}, now {1}: done {2}")
  @CsvSource({"100, 105, false", "100, 106, true", "100, 120, true", "100, 100, false"})
  @DisplayName("a change ends after its 6 ticks")
  void done(final long started, final long now, final boolean done) {
    assertEquals(done, ChangeRules.done(started, now, 6));
  }

  @ParameterizedTest(name = "landed {0}, spent {1}, now {2}: {3}")
  @CsvSource({
    "100, false, 100, true",
    "100, false, 110, true",
    "100, false, 111, false",
    "100, true, 101, false",
    "100, false, 99, false"
  })
  @DisplayName("a change strikes only within 10 ticks of an unspent landed blow")
  void strikeOpen(final long landed, final boolean spent, final long now, final boolean open) {
    assertEquals(open, ChangeRules.strikeOpen(landed, spent, now, 10));
  }

  @ParameterizedTest(name = "reach now {0}, weapon's reach on it {1}, strike {2}: {3}")
  @CsvSource({
    "3.0, 0.0, 1.5, 4.5",
    "4.5, 1.5, 0.0, 3.0",
    "4.5, 1.5, 1.5, 4.5",
    "3.0, 0.0, 0.0, 3.0",
    "5.0, 0.0, 1.5, 6.5",
    "1.0, 2.0, 1.0, 1.0"
  })
  @DisplayName(
      "a strike reaches the holder's own reach without the reach the weapon still adds, plus the"
          + " strike's, whichever form the weapon was in")
  void strikeReach(final double now, final double form, final double strike, final double reach) {
    assertEquals(reach, ChangeRules.strikeReach(now, form, strike), 1.0E-9);
  }

  @ParameterizedTest(name = "distance squared {0}, reach {1}: {2}")
  @CsvSource({"8.99, 3.0, true", "9.0, 3.0, false", "20.0, 4.5, true", "20.25, 4.5, false"})
  @DisplayName("a strike lands only on a creature inside its reach")
  void inReach(final double squared, final double reach, final boolean inside) {
    assertEquals(inside, ChangeRules.inReach(squared, reach));
  }

  @ParameterizedTest(name = "finished {0}, now {1}, pace {2}: {3} left")
  @CsvSource({
    "100, 100, 20, 20",
    "100, 105, 20, 15",
    "100, 120, 20, 0",
    "100, 400, 20, 0",
    "100, 99, 20, 20"
  })
  @DisplayName("after a change the new pace runs from when the change finished")
  void paceLeft(final long finished, final long now, final int pace, final int left) {
    assertEquals(left, ChangeRules.paceLeft(finished, now, pace));
  }

  @ParameterizedTest(name = "drawn long {0}, may open {1}: {2}")
  @CsvSource({"true, false, true", "false, true, true", "false, false, false", "true, true, true"})
  @DisplayName("a weapon always closes, and opens only when its cast is not waiting")
  void opens(final boolean drawnLong, final boolean opensLong, final boolean opens) {
    assertEquals(opens, ChangeRules.opens(drawnLong, opensLong));
  }

  @ParameterizedTest(name = "strike damage {0}: {1}")
  @CsvSource({"0.0, false", "5.0, true", "8.0, true"})
  @DisplayName("a change into a form with no strike claims no landed blow")
  void claimsStrike(final float damage, final boolean claims) {
    assertEquals(claims, ChangeRules.claimsStrike(damage));
  }
}
