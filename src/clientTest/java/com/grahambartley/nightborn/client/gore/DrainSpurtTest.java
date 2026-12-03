package com.grahambartley.nightborn.client.gore;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.client.state.GoreLevel;
import net.minecraft.client.option.ParticlesMode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DrainSpurtTest {

  @ParameterizedTest(name = "gore {0}, particles {1}, {2} ticks held at {3} health: {4} drops, {5}")
  @CsvSource({
    "FULL, ALL, 0, 1.0, 12, FRESH",
    "FULL, ALL, 8, 1.0, 12, FRESH",
    "FULL, ALL, 3, 1.0, 1, FRESH",
    "FULL, ALL, 1, 1.0, 0, FRESH",
    "FULL, DECREASED, 16, 1.0, 6, FRESH",
    "REDUCED, ALL, 16, 1.0, 6, DRIED",
    "REDUCED, ALL, 3, 1.0, 0, DRIED",
    "REDUCED, DECREASED, 24, 1.0, 3, DRIED",
    "FULL, ALL, 18, 0.0, 12, FRESH",
    "FULL, ALL, 8, 0.0, 0, FRESH",
    "OFF, ALL, 8, 1.0, 0, HIDDEN",
    "FULL, MINIMAL, 8, 1.0, 0, FRESH",
    "FULL, ALL, -8, 1.0, 0, FRESH"
  })
  @DisplayName(
      "a drained throat spurts on each beat and dribbles between, fewer and darker as gore drops")
  void spurts(
      final GoreLevel gore,
      final ParticlesMode particles,
      final long sinceHeld,
      final float health,
      final int drops,
      final SplatterLook look) {
    assertEquals(new DrainSpurt(drops, look), DrainSpurt.of(gore, particles, sinceHeld, health));
  }

  @ParameterizedTest(name = "health {0}: a beat every {1} ticks")
  @CsvSource({"1.0, 8", "0.5, 13", "0.0, 18", "1.5, 8", "-1.0, 18"})
  @DisplayName("the heart slows as the victim is drained")
  void beatTicks(final float health, final int ticks) {
    assertEquals(ticks, DrainSpurt.beatTicks(health));
  }

  @ParameterizedTest(name = "away {0}, left {1}, swing {2}: {3}")
  @CsvSource({"90, true, 75, 15", "90, false, 75, 165", "0, true, 0, 0"})
  @DisplayName("spurts fly out to either side of the bite")
  void sprayYaw(final float away, final boolean left, final float swing, final float yaw) {
    assertEquals(yaw, DrainSpurt.sprayYaw(away, left, swing), 1.0E-5F);
  }
}
