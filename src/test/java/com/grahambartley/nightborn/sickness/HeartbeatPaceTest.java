package com.grahambartley.nightborn.sickness;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HeartbeatPaceTest {

  @ParameterizedTest(name = "{0} of {1} ticks left: a beat every {2}")
  @CsvSource({
    "8000, 8000, 30",
    "4000, 8000, 21",
    "0, 8000, 12",
    "9000, 8000, 30",
    "-10, 8000, 12",
    "100, 0, 12"
  })
  @DisplayName("the heart races as the turning nears")
  void interval(final int left, final int stageTicks, final int interval) {
    assertEquals(interval, HeartbeatPace.interval(left, stageTicks));
  }

  @ParameterizedTest(name = "last {0}, now {1}, every {2}: due {3}")
  @CsvSource({
    "100, 100, 12, false",
    "100, 111, 12, false",
    "100, 112, 12, true",
    "100, 140, 30, true",
    "500, 20, 30, true"
  })
  @DisplayName("a beat plays once its interval has passed, or at once after the clock goes back")
  void due(final long last, final long now, final int interval, final boolean due) {
    assertEquals(due, HeartbeatPace.due(last, now, interval));
  }
}
