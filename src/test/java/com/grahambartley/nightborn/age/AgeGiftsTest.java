package com.grahambartley.nightborn.age;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.config.AgeSettings;
import com.grahambartley.nightborn.config.NightbornConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AgeGiftsTest {

  @ParameterizedTest(name = "rank {0} -> {1} health, blow {2}, {3} blood")
  @CsvSource({
    "-1, 40, 4.0, 0",
    "0, 40, 4.0, 0",
    "1, 50, 5.04, 4",
    "2, 62, 6.35, 8",
    "3, 78, 8.0, 12"
  })
  @DisplayName("each stage grows health by a quarter and the bare-hand blow by a quarter again")
  void gifts(final int rank, final double health, final double blow, final int blood) {
    final AgeGifts gifts = AgeGifts.of(rank, NightbornConfig.DEFAULTS.age(), 3);
    assertEquals(health, gifts.health());
    assertEquals(blow, AgeGifts.FIST + 3 + gifts.damage(), 0.01);
    assertEquals(blood, gifts.bloodBar());
  }

  @ParameterizedTest(name = "base {0}, {1}% a stage, rank {2} -> {3} health")
  @CsvSource({"40, 0, 3, 40", "50, 25, 1, 62", "40, 50, 2, 90", "1, 100, 3, 8"})
  @DisplayName("the health curve follows the server's base and growth")
  void curveFollowsSettings(
      final int base, final int percent, final int rank, final double health) {
    final AgeSettings settings =
        new AgeSettings(10, 40, 100, 100, 500, 1500, base, percent, 26, 2, 10);
    assertEquals(health, AgeGifts.of(rank, settings, 3).health());
  }

  @ParameterizedTest(name = "bare hands {0}, rank {1} -> {2} extra")
  @CsvSource({"3, 0, 0.0", "0, 1, 0.26", "7, 1, 2.08", "3, 3, 4.0015"})
  @DisplayName("the stage's extra damage grows the whole fist blow, not only the base")
  void damageGrowsTheWholeBlow(final int bareHands, final int rank, final double extra) {
    assertEquals(
        extra, AgeGifts.of(rank, NightbornConfig.DEFAULTS.age(), bareHands).damage(), 0.001);
  }

  @ParameterizedTest(name = "rank {0}, {1}% -> x{2}")
  @CsvSource({
    "0, 10, 1.0",
    "1, 10, 0.9",
    "2, 10, 0.8",
    "3, 10, 0.7",
    "3, 0, 1.0",
    "3, 30, 0.1",
    "9, 30, 0.1",
    "-2, 10, 1.0",
    "2, -5, 1.0"
  })
  @DisplayName("blood drains slower with each stage and never stops")
  void drainsSlower(final int rank, final int percent, final double share) {
    assertEquals(share, AgeGifts.drainShare(rank, percent), 1e-9);
  }

  @ParameterizedTest(name = "{0} health over base {1} under x{2} -> {3}")
  @CsvSource({
    "40, 20, 1.0, 0",
    "78, 20, 1.0, 19",
    "50, 20, 1.0, 5",
    "30, 20, 1.0, -5",
    "50, 20, 0.0, 30",
    "50, 20, -3.0, 30"
  })
  @DisplayName("the modifier lands the vampire's doubled health on the target exactly")
  void modifierAllowsForDoubling(
      final double health, final double base, final double multiplier, final double modifier) {
    assertEquals(modifier, new AgeGifts(health, 0, 0).healthModifier(base, multiplier), 0.0001);
  }
}
