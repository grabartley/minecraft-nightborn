package com.grahambartley.nightborn.client.anim;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.ward.CrucifixRaise;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CrucifixCueTest {

  private static final int CLIP = 80;

  @ParameterizedTest(name = "raised until {0}, rest until {1}, tick {2}, shown {3}: {4} {5} {6}")
  @CsvSource({
    "180, 260, 100, 0, START, 180, 0",
    "180, 260, 140, 0, START, 180, 40",
    "180, 260, 140, 180, NONE, 180, 0",
    "180, 260, 179, 0, START, 180, 79",
    "180, 260, 180, 180, NONE, 0, 0",
    "120, 200, 121, 180, STOP, 0, 0",
    "180, 260, 300, 0, NONE, 0, 0",
    "400, 480, 330, 180, START, 400, 10"
  })
  @DisplayName(
      "a watcher plays the raise from where it stands, once, and drops it if it is lowered early")
  void decide(
      final long raisedUntil,
      final long restUntil,
      final long now,
      final long shown,
      final CrucifixCue.Act act,
      final long nextShown,
      final int elapsed) {
    assertEquals(
        new CrucifixCue.Decision(act, nextShown, elapsed),
        CrucifixCue.decide(
            new CrucifixRaise(raisedUntil, restUntil, false, false), now, shown, CLIP));
  }
}
