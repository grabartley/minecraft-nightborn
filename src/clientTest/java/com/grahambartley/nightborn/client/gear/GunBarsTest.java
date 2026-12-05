package com.grahambartley.nightborn.client.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GunBarsTest {

  @ParameterizedTest(name = "{0} of {1} shots: {2} marks")
  @CsvSource({
    "20, 20, 5",
    "19, 20, 5",
    "16, 20, 4",
    "1, 20, 1",
    "0, 20, 0",
    "-1, 20, 0",
    "5, 0, 0",
    "64, 20, 5"
  })
  @DisplayName(
      "the powder marks fall one for each fifth of the charge, and the last shot keeps one")
  void marks(final int powder, final int shotsPerPowder, final int marks) {
    assertEquals(marks, GunBars.marks(powder, shotsPerPowder));
  }

  @ParameterizedTest(name = "{0}: {1} pixels")
  @CsvSource({"0, 0", "0.5, 7", "1, 13", "2, 13", "-1, 0"})
  @DisplayName("the fouling bar fills the durability bar's width as the gun fouls")
  void fouledWidth(final double share, final int width) {
    assertEquals(width, GunBars.fouledWidth(share));
  }
}
