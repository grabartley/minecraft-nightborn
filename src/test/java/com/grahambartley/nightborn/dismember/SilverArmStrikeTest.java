package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SilverArmStrikeTest {

  @ParameterizedTest(name = "vampire {0}, silver arm {1}, silver weapon {2}: +{3}")
  @CsvSource({
    "true, true, false, 6",
    "true, true, true, 2",
    "true, false, false, 0",
    "true, false, true, 0",
    "false, true, false, 0",
    "false, true, true, 0"
  })
  @DisplayName("a silver sword arm strikes as silver against a vampire, with its own bonus on top")
  void bonus(
      final boolean vampire,
      final boolean silverArm,
      final boolean silverWeapon,
      final float expected) {
    assertEquals(expected, SilverArmStrike.bonus(vampire, silverArm, silverWeapon, 4.0F, 2.0F));
  }
}
