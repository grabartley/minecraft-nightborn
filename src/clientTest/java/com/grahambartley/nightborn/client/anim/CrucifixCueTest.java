package com.grahambartley.nightborn.client.anim;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.ward.CrucifixRaise;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CrucifixCueTest {

  @ParameterizedTest(name = "raised until {0}, tick {1}, shown {2}: {3}, then shown {4}")
  @CsvSource({
    "180, 100, 0, START, 180",
    "180, 140, 0, START, 180",
    "180, 140, 180, NONE, 180",
    "180, 180, 180, STOP, 0",
    "120, 121, 180, STOP, 0",
    "120, 119, 180, NONE, 180",
    "180, 300, 0, NONE, 0",
    "400, 330, 180, START, 400"
  })
  @DisplayName(
      "a watcher starts the raise once, keeps it while it is up, and drops it when it ends or is"
          + " cut short")
  void decide(
      final long raisedUntil,
      final long now,
      final long shown,
      final CrucifixCue.Act act,
      final long nextShown) {
    assertEquals(
        new CrucifixCue.Decision(act, nextShown),
        CrucifixCue.decide(
            new CrucifixRaise(raisedUntil, raisedUntil + 80, false, false), now, shown));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({
    "crucifix_raise_right, true",
    "crucifix_raise_left, true",
    "power_rebuke, false",
    "'', false"
  })
  @DisplayName("a watcher only ever stops a raise clip, never another power's")
  void owns(final String clip, final boolean owned) {
    assertEquals(owned, CrucifixCue.owns(clip));
  }
}
