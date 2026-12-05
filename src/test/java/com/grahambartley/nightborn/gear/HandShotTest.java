package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HandShotTest {

  private static final double CLOSE = 1.0E-6;

  @ParameterizedTest(name = "{0} damage at speed {1}: base {2}")
  @CsvSource({"5, 3.15, 1.5873016", "5, 1.6, 3.125", "9, 3.0, 3.0", "5, 0.0, 5.0"})
  @DisplayName("the base damage times the shot's speed is the damage the bolt lands")
  void baseDamage(final int damage, final float speed, final double base) {
    assertEquals(base, HandShot.baseDamage(damage, speed), CLOSE);
  }

  @ParameterizedTest(name = "{0} blocks out, true to {1}: gravity {2}")
  @CsvSource({"0.0, 12, 0.0", "11.9, 12, 0.0", "12.0, 12, 0.0", "12.1, 12, 0.2", "30.0, 12, 0.2"})
  @DisplayName("a hand shot flies true to its range, then drops quickly")
  void gravity(final double travelled, final int trueBlocks, final double gravity) {
    assertEquals(gravity, HandShot.gravity(travelled, trueBlocks), CLOSE);
  }

  @ParameterizedTest(name = "{0} seconds: {1} ticks")
  @CsvSource({"6.0, 120", "5.25, 105", "0.0, 0", "-1.0, 0"})
  @DisplayName("charge seconds become whole pull ticks, never fewer than none")
  void pullTicks(final float seconds, final int ticks) {
    assertEquals(ticks, HandShot.pullTicks(seconds));
  }

  @ParameterizedTest(name = "{0} ticks: {1} seconds")
  @CsvSource({"120, 6.0", "30, 1.5", "0, 0.0"})
  @DisplayName("ticks read back as seconds")
  void seconds(final int ticks, final float seconds) {
    assertEquals(seconds, HandShot.seconds(ticks), CLOSE);
  }

  @ParameterizedTest(name = "blur {0}: spread {1}")
  @CsvSource({"0.0, 1.0", "0.45, 3.5", "0.9, 6.0", "2.0, 6.0", "-1.0, 1.0"})
  @DisplayName("a keen shooter aims tight and a blurred one sprays")
  void spread(final float blur, final float spread) {
    assertEquals(spread, HandShot.spread(blur), CLOSE);
  }

  @ParameterizedTest(
      name = "blocked {0}, hand shot {1}, vampire {2}, winding up {3}: interrupts {4}")
  @CsvSource({
    "false, true, true, true, true",
    "true, true, true, true, false",
    "false, false, true, true, false",
    "false, true, true, false, false",
    "false, true, false, true, false",
    "false, true, false, false, false"
  })
  @DisplayName("only an unblocked hand shot on a vampire caught winding up interrupts")
  void interrupts(
      final boolean blocked,
      final boolean handShot,
      final boolean vampire,
      final boolean windingUp,
      final boolean interrupts) {
    assertEquals(interrupts, HandShot.interrupts(blocked, handShot, vampire, windingUp));
  }

  @ParameterizedTest(name = "reloading {0}, attacks with the reloading hand {1}: breaks {2}")
  @CsvSource({
    "true, false, true",
    "true, true, false",
    "false, false, false",
    "false, true, false"
  })
  @DisplayName("a blow with the other hand breaks a hand crossbow reload")
  void breaksReload(final boolean reloading, final boolean sameHand, final boolean breaks) {
    assertEquals(breaks, HandShot.breaksReload(reloading, sameHand));
  }

  @ParameterizedTest(name = "{0} with the right arm {1}: {2}")
  @CsvSource({
    "shot, true, hand_crossbow_shot_right",
    "shot, false, hand_crossbow_shot_left",
    "reload, true, hand_crossbow_reload_right",
    "reload, false, hand_crossbow_reload_left"
  })
  @DisplayName("each clip is named for the arm that holds the hand crossbow")
  void clip(final String action, final boolean rightArm, final String clip) {
    assertEquals(clip, HandShot.clip(action, rightArm));
  }
}
