package com.grahambartley.nightborn.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RigArmorSpanTest {

  @ParameterizedTest(name = "below the joint {0}, anchor {1} tall, piece {2} tall -> {3}")
  @CsvSource({
    "false, 12, 12, WHOLE",
    "true, 12, 12, WHOLE",
    "false, 6, 12, UPPER",
    "true, 6, 12, LOWER",
    "false, 11.995, 12, WHOLE",
    "false, 8, 8, WHOLE"
  })
  @DisplayName("an anchor as tall as its piece wears all of it, and a shorter one wears its half")
  void of(final boolean below, final double anchor, final double piece, final RigArmorSpan span) {
    assertEquals(span, RigArmorSpan.of(below, anchor, piece));
    assertEquals(span != RigArmorSpan.WHOLE, span.split());
  }

  @ParameterizedTest(name = "{0} wearing {1} under {2} -> drawn {3}")
  @CsvSource({
    "WHOLE, right_shin, armorRightLeg, true",
    "WHOLE, dyed_right_leg, armorRightLeg, true",
    "UPPER, armorRightLeg, '', true",
    "UPPER, dyed_right_leg, armorRightLeg, true",
    "UPPER, right_ribbon, right_garter, true",
    "UPPER, right_cuff, armorRightBoot, true",
    "UPPER, right_shin, armorRightLeg, false",
    "UPPER, left_shin, armorLeftBoot, false",
    "LOWER, armorLeftLeg, '', true",
    "LOWER, left_shin, armorLeftLeg, true",
    "LOWER, dyed_left_calf, left_shin, true",
    "LOWER, left_lace, dyed_left_hem, true",
    "LOWER, dyed_left_leg, armorLeftLeg, false",
    "UPPER, dyed_right_shin, armorRightLeg, true",
    "LOWER, dyed_right_shin, armorRightLeg, false",
    "LOWER, left_cuff, armorLeftBoot, false"
  })
  @DisplayName("the thigh wears every bone but the shin's, and the shin wears only its own")
  void draws(final RigArmorSpan span, final String bone, final String parent, final boolean drawn) {
    assertEquals(drawn, span.draws(bone, parent));
  }
}
