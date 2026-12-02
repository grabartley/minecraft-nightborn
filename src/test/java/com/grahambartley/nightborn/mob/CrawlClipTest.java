package com.grahambartley.nightborn.mob;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class CrawlClipTest {

  @ParameterizedTest(
      name =
          "crawling {0}, falling {1}, rising {2}, dying {3}, hurt {4}, striking {5}, feeding {6},"
              + " swing {7}, turn {8}, right arm {9}, left arm {10}, bites {11}: {12}")
  @CsvSource({
    "false, false, false, false, false, false, false, 0.9, 0.0, true, true, true, ",
    "false, false, true, false, false, false, false, 0.0, 0.0, true, true, true, RISE",
    "true, false, true, false, true, true, true, 0.9, 0.0, true, true, true, RISE",
    "false, false, false, true, true, true, false, 0.9, 9.0, true, true, true, IDLE",
    "false, false, false, true, false, false, false, 0.0, 0.0, false, true, false, IDLE_LEFT_ARM",
    "false, false, false, true, false, false, false, 0.0, 0.0, false, false, true, LIMBLESS_IDLE",
    "true, true, false, false, true, true, true, 0.9, 9.0, true, true, true, FALL",
    "true, false, false, false, true, true, true, 0.9, 9.0, true, true, true, STRIKE_RIGHT",
    "true, false, false, false, true, false, true, 0.9, 9.0, true, true, true, HURT",
    "true, false, false, false, false, true, true, 0.9, 0.0, true, true, true, STRIKE_RIGHT",
    "true, false, false, false, false, true, false, 0.0, 0.0, true, false, false, STRIKE_RIGHT",
    "true, false, false, false, false, true, false, 0.0, 0.0, false, true, false, STRIKE_LEFT",
    "true, false, false, false, false, true, false, 0.0, 0.0, false, false, true, STRIKE_BITE",
    "true, false, false, false, false, true, false, 0.0, 0.0, false, false, false, LIMBLESS_IDLE",
    "true, false, false, false, false, false, true, 0.9, 0.0, true, true, true, BITE",
    "true, false, false, false, false, false, true, 0.0, 0.0, true, true, false, IDLE",
    "true, false, false, false, false, false, false, 0.0, 0.0, true, true, false, IDLE",
    "true, false, false, false, false, false, false, 0.3, 0.0, true, true, false, MOVE",
    "true, false, false, false, false, false, false, 0.0, 3.0, true, true, false, MOVE",
    "true, false, false, false, false, false, false, 0.0, -3.0, true, true, false, MOVE",
    "true, false, false, false, false, false, false, 0.0, 1.5, true, true, false, IDLE",
    "true, false, false, false, false, false, false, 0.9, 0.0, true, false, false, MOVE_RIGHT_ARM",
    "true, false, false, false, false, false, false, 0.0, 0.0, true, false, false, IDLE_RIGHT_ARM",
    "true, false, false, false, false, false, false, 0.9, 0.0, false, true, false, MOVE_LEFT_ARM",
    "true, false, false, false, false, false, false, 0.0, 0.0, false, true, false, IDLE_LEFT_ARM",
    "true, false, false, false, false, false, false, 0.9, 0.0, false, false, true, LIMBLESS",
    "true, false, false, false, false, false, false, 0.0, 0.0, false, false, true, LIMBLESS_IDLE"
  })
  @DisplayName(
      "getting up wins, a body dying on the ground stays down, then the fall, a strike with the"
          + " arm it still has or a bite, a flinch, feeding, and then crawling or lying still on"
          + " whichever arms are left")
  void picks(
      final boolean crawling,
      final boolean falling,
      final boolean rising,
      final boolean dying,
      final boolean hurt,
      final boolean striking,
      final boolean feeding,
      final float limbSwing,
      final float turn,
      final boolean rightArm,
      final boolean leftArm,
      final boolean bites,
      final CrawlClip expected) {
    assertEquals(
        Optional.ofNullable(expected),
        CrawlClip.of(
            new CrawlClip.Cue(
                crawling, falling, rising, dying, hurt, striking, feeding, limbSwing, turn,
                rightArm, leftArm, bites)));
  }

  @ParameterizedTest(name = "{0}: strike {1}")
  @CsvSource({
    "STRIKE_RIGHT, true",
    "STRIKE_LEFT, true",
    "STRIKE_BITE, true",
    "BITE, false",
    "HURT, false",
    "FALL, false",
    "MOVE, false"
  })
  @DisplayName("only an attack from the ground counts as a strike, not feeding")
  void strike(final CrawlClip clip, final boolean strike) {
    assertEquals(strike, clip.strike());
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(
      value = CrawlClip.class,
      names = {"BITE", "STRIKE_BITE"},
      mode = EnumSource.Mode.EXCLUDE)
  @DisplayName("every clip that hunters and vampires share ships in each rig's animation file")
  void shipsForEveryRig(final CrawlClip clip) {
    assertTrue(ShippedClips.of("vampire").contains(clip.animation()));
    assertTrue(ShippedClips.of("vampire_lord").contains(clip.animation()));
    assertTrue(ShippedClips.of("hunter").contains(clip.animation()));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"vampire", "vampire_lord"})
  @DisplayName("the bite from the ground ships for every vampire rig")
  void biteShipsForVampires(final String rig) {
    assertTrue(ShippedClips.of(rig).contains(CrawlClip.BITE.animation()));
    assertEquals(CrawlClip.BITE.animation(), CrawlClip.STRIKE_BITE.animation());
  }
}
