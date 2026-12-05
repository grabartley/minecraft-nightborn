package com.grahambartley.nightborn.seeker;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.UUID;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SeeingTest {

  private static final SightPower POWER =
      new SightPower(24.0F, 120, 0, List.of(), List.of(Identifier.of("nightborn", "core/vanish")));

  @ParameterizedTest(name = "cast at {0}, now {1}: lasts {2}")
  @CsvSource({"0, 0, true", "0, 119, true", "0, 120, false", "100, 219, true"})
  @DisplayName("true sight lasts its time from the cast")
  void lasts(final long cast, final long now, final boolean lasts) {
    assertEquals(lasts, Seeing.of(cast, POWER).lasts(now));
  }

  @ParameterizedTest(name = "{0} at {1} ticks, {2} blocks away: barred {3}")
  @CsvSource({
    "core/vanish, 0, 10, true",
    "core/vanish, 119, 24, true",
    "core/vanish, 120, 10, false",
    "core/vanish, 0, 25, false",
    "occult/mist_form, 0, 10, false"
  })
  @DisplayName("true sight bars only the powers it names, within its reach and time")
  void bars(final String power, final long now, final double blocks, final boolean barred) {
    assertEquals(
        barred, Seeing.of(0L, POWER).bars(Identifier.of("nightborn", power), now, blocks * blocks));
  }

  @ParameterizedTest(name = "seen {0} times before -> first {1}")
  @CsvSource({"0, true", "1, false", "3, false"})
  @DisplayName("a vampire is told it is seen only the first time")
  void firstSight(final int before, final boolean first) {
    final Seeing seeing = Seeing.of(0L, POWER);
    final UUID vampire = new UUID(0L, 7L);
    for (int i = 0; i < before; i++) {
      seeing.firstSight(vampire);
    }
    assertEquals(first, seeing.firstSight(vampire));
  }
}
