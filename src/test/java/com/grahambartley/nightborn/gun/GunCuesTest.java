package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GunCuesTest {

  @ParameterizedTest(name = "{0}, right arm {1}: {2}")
  @CsvSource({
    "aim, true, pistol_aim_right",
    "shot, false, pistol_shot_left",
    "misfire, true, pistol_misfire_right",
    "prime, false, pistol_prime_left",
    "seat, true, pistol_seat_right",
    "ram, false, pistol_ram_left",
    "clean, true, pistol_clean_right"
  })
  @DisplayName("each action has a clip for each arm, and every one is the pistol's")
  void clip(final String action, final boolean rightArm, final String clip) {
    assertEquals(clip, GunCues.clip(action, rightArm));
    assertEquals(true, GunCues.owns(clip));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({"crucifix_raise, false", "hand_crossbow_shot_left, false", "pistol_shot_left, true"})
  @DisplayName("only the pistol's clips belong to it")
  void owns(final String clip, final boolean owns) {
    assertEquals(owns, GunCues.owns(clip));
  }

  @ParameterizedTest(name = "main arm {0}, {1}: right arm {2}")
  @CsvSource({
    "RIGHT, MAIN_HAND, true",
    "RIGHT, OFF_HAND, false",
    "LEFT, MAIN_HAND, false",
    "LEFT, OFF_HAND, true"
  })
  @DisplayName("the clip plays on the arm that holds the gun")
  void rightArm(final Arm mainArm, final Hand hand, final boolean right) {
    assertEquals(right, GunCues.rightArm(mainArm, hand));
  }
}
