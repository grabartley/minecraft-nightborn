package com.grahambartley.nightborn.slayer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LungesTest {

  @ParameterizedTest(name = "a stake's blow of {0} with {1} more: {2}")
  @CsvSource({"6, 0.5, 9", "4, 0, 4", "10, 1, 20"})
  @DisplayName("a lunge strikes with a stake's blow and its extra share")
  void blow(final float stakeBlow, final float share, final float blow) {
    assertEquals(blow, Lunges.blow(stakeBlow, share), 1.0E-6F);
  }

  @ParameterizedTest(name = "holds a stake {0}, carries one to draw {1}: armed {2}")
  @CsvSource({"true, false, true", "false, true, true", "true, true, true", "false, false, false"})
  @DisplayName("a caster can lunge with a stake in hand or one it can draw")
  void armedWithAStakeInHandOrToDraw(
      final boolean holdsStake, final boolean carriesStake, final boolean armed) {
    assertEquals(armed, Lunges.armed(holdsStake, carriesStake));
  }

  @ParameterizedTest(name = "holds a stake {0}, draws stakes {1}: draws first {2}")
  @CsvSource({
    "false, true, true",
    "true, true, false",
    "false, false, false",
    "true, false, false"
  })
  @DisplayName("a hunter mob draws its stake before it lunges, unless it already holds one")
  void drawsTheStakeOnlyWhenNotHoldingOne(
      final boolean holdsStake, final boolean drawer, final boolean drawsFirst) {
    assertEquals(drawsFirst, Lunges.drawsFirst(holdsStake, drawer));
  }
}
