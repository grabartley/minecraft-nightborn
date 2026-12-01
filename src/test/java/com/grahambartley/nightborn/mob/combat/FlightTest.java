package com.grahambartley.nightborn.mob.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.dismember.BodyState;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class FlightTest {

  @ParameterizedTest(name = "decides {0}")
  @ValueSource(booleans = {true, false})
  @DisplayName("a cut is judged once, however often it is looked at")
  void judgesEachCutOnce(final boolean flees) {
    final Flight flight = new Flight();
    final AtomicInteger rolls = new AtomicInteger();
    for (int look = 0; look < 5; look++) {
      flight.judge(
          100L,
          100L + look,
          () -> {
            rolls.incrementAndGet();
            return flees;
          });
    }
    assertEquals(1, rolls.get());
    assertEquals(flees, flight.fleeing());
  }

  @ParameterizedTest(name = "first {0}, second {1}: fleeing {2}")
  @CsvSource({"false, false, false", "false, true, true", "true, false, true", "true, true, true"})
  @DisplayName("a new cut is judged again, and a mob already fleeing keeps fleeing")
  void newCut(final boolean first, final boolean second, final boolean fleeing) {
    final Flight flight = new Flight();
    flight.judge(100L, 110L, () -> first);
    flight.judge(200L, 210L, () -> second);
    assertEquals(fleeing, flight.fleeing());
  }

  @ParameterizedTest(name = "cut at {0}")
  @ValueSource(longs = {100L, 5000L})
  @DisplayName("an ended flight stays ended until another cut is judged")
  void ends(final long cutAt) {
    final Flight flight = new Flight();
    flight.judge(cutAt, cutAt, () -> true);
    flight.end();
    flight.judge(cutAt, cutAt + 1, () -> true);
    assertEquals(false, flight.fleeing());
    flight.judge(BodyState.NEVER, cutAt + 2, () -> true);
    assertEquals(false, flight.fleeing());
  }

  @ParameterizedTest(name = "cut {0} ticks ago")
  @ValueSource(longs = {101L, 6000L})
  @DisplayName("an old cut found after a reload is not judged again")
  void oldCutsAreNotRejudged(final long ago) {
    final Flight flight = new Flight();
    flight.judge(1000L, 1000L + ago, () -> true);
    assertEquals(false, flight.fleeing());
  }
}
