package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BraceRulesTest {

  static final Identifier SOUND = Identifier.of("nightborn", "item.boar_spear.stop");

  static final TrickBrace SPEAR = new TrickBrace(0.6, 0.9, 90.0F, 2.5, 10, 6.0F, 40, 80, SOUND);

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "head on at 2 blocks, 2.0, true, true, 0.0, 2.0, true",
    "at the reach, 2.5, true, true, 0.0, 2.5, true",
    "just past the reach, 2.6, true, true, 0.0, 2.6, false",
    "walking in, 2.0, false, true, 0.0, 2.0, false",
    "charging someone else, 2.0, true, false, 0.0, 2.0, false",
    "44 degrees off the point, 2.0, true, true, 1.39, 1.44, true",
    "46 degrees off the point, 2.0, true, true, 1.44, 1.39, false",
    "from the side, 2.0, true, true, 2.0, 0.0, false",
    "from behind, 2.0, true, true, 0.0, -2.0, false"
  })
  @DisplayName("a brace stops only a charge at it, from the front and within its reach")
  void meets(
      final String name,
      final double distance,
      final boolean charging,
      final boolean aims,
      final double toX,
      final double toZ,
      final boolean meets) {
    assertEquals(meets, BraceRules.meets(SPEAR, distance, charging, aims, 0.0, 1.0, toX, toZ));
  }

  @ParameterizedTest(name = "last stop {0}, now {1}: {2}")
  @CsvSource({"100, 179, false", "100, 180, true", "100, 100, false", "0, 1000, true"})
  @DisplayName("a brace stops at most one charge every four seconds")
  void rested(final long last, final long now, final boolean rested) {
    assertEquals(rested, BraceRules.rested(last, now, SPEAR.restTicks()));
  }
}
