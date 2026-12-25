package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GunCuesTest {

  @ParameterizedTest(name = "{0}, right arm {1}: {2}")
  @CsvSource({"aim, true, pistol_aim_right", "aim, false, pistol_aim_left"})
  @DisplayName("each action has a clip for each arm")
  void clip(final String action, final boolean rightArm, final String clip) {
    assertEquals(clip, GunCues.clip(action, rightArm));
  }

  @ParameterizedTest(name = "{0} in the {2} of a {1}-armed holder: {3}")
  @CsvSource({
    "shot, RIGHT, MAIN_HAND, pistol_shot_right",
    "misfire, RIGHT, OFF_HAND, pistol_misfire_left",
    "charge, RIGHT, MAIN_HAND, pistol_prime_right",
    "prime, LEFT, MAIN_HAND, pistol_prime_left",
    "seat, LEFT, OFF_HAND, pistol_seat_right",
    "ram, RIGHT, MAIN_HAND, pistol_ram_right",
    "clean, RIGHT, MAIN_HAND, pistol_clean_right",
    "inspect, RIGHT, MAIN_HAND,",
    "bash, RIGHT, MAIN_HAND,"
  })
  @DisplayName("a cue plays the clip of its action on the holding arm, or none if it has no clip")
  void cue(final String action, final Arm mainArm, final Hand hand, final String clip) {
    assertEquals(Optional.ofNullable(clip), GunCues.clip(mainArm, hand, action));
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
