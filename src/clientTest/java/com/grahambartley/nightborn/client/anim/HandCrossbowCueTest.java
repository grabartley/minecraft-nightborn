package com.grahambartley.nightborn.client.anim;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HandCrossbowCueTest {

  @ParameterizedTest(name = "wanted ''{0}'', playing ''{1}'': {2}")
  @CsvSource({
    "hand_crossbow_reload_left, '', START",
    "hand_crossbow_reload_left, hand_crossbow_reload_left, NONE",
    "hand_crossbow_reload_right, hand_crossbow_reload_left, START",
    "hand_crossbow_reload_left, raise_crucifix_left, START",
    "'', hand_crossbow_reload_left, STOP",
    "'', hand_crossbow_shot_left, NONE",
    "'', raise_crucifix_left, NONE",
    "'', '', NONE"
  })
  @DisplayName("a reload clip plays while drawing and stops after, leaving other clips alone")
  void decides(final String wanted, final String playing, final HandCrossbowCue.Act act) {
    assertEquals(
        act,
        HandCrossbowCue.decide(wanted.isEmpty() ? Optional.empty() : Optional.of(wanted), playing));
  }
}
