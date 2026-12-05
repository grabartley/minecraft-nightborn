package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.Arm;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SidearmTest {

  @ParameterizedTest(name = "held {0}, loaded {1}, bolts left {2}, foe pressing {3}: reloads {4}")
  @CsvSource({
    "true, false, true, false, true",
    "true, true, true, false, false",
    "true, false, false, false, false",
    "true, false, true, true, false",
    "false, false, true, false, false"
  })
  @DisplayName("a hunter reloads an empty hand crossbow only while its foe is not pressing it")
  void reloads(
      final boolean held,
      final boolean loaded,
      final boolean boltsLeft,
      final boolean inReach,
      final boolean reloads) {
    assertEquals(reloads, Sidearm.reloads(held, loaded, boltsLeft, inReach));
  }

  @ParameterizedTest(name = "hunting {0}, foe pressing {1}: drops the reload {2}")
  @CsvSource({"true, false, false", "true, true, true", "false, false, true", "false, true, true"})
  @DisplayName("a reload is dropped once the hunt ends or the foe presses in")
  void drops(final boolean hunting, final boolean inReach, final boolean drops) {
    assertEquals(drops, Sidearm.drops(hunting, inReach));
  }

  @ParameterizedTest(name = "main arm {0}: {1} and {2}")
  @CsvSource({
    "RIGHT, HAND_CROSSBOW_SHOT_LEFT, HAND_CROSSBOW_RELOAD_LEFT",
    "LEFT, HAND_CROSSBOW_SHOT_RIGHT, HAND_CROSSBOW_RELOAD_RIGHT"
  })
  @DisplayName("the off-hand clips play on the arm that is not the main one")
  void clips(final Arm mainArm, final HunterAction shot, final HunterAction reload) {
    assertEquals(shot, Sidearm.shot(mainArm));
    assertEquals(reload, Sidearm.reload(mainArm));
  }
}
