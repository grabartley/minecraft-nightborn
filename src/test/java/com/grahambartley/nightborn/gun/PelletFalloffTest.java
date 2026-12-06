package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PelletFalloffTest {

  @ParameterizedTest(name = "{0} blocks: {1}")
  @CsvSource({
    "0, 1.0",
    "2, 1.0",
    "4, 1.0",
    "6, 0.625",
    "8, 0.25",
    "10, 0.125",
    "12, 0.0",
    "20, 0.0"
  })
  @DisplayName("a pellet keeps full damage to 4 blocks, a quarter at 8 and nothing at 12")
  void falloff(final double distance, final double share) {
    assertEquals(share, PelletFalloff.share(distance, 4, 8, 12), 1.0E-9);
  }
}
