package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GunSidearmTest {

  @ParameterizedTest(name = "held {0}, loaded {1}, can reload {2}, foe in reach {3}: {4}")
  @CsvSource({
    "true, false, true, false, true",
    "true, false, true, true, false",
    "true, true, true, false, false",
    "true, false, false, false, false",
    "false, false, true, false, false"
  })
  @DisplayName("a hunter reloads an empty pistol only while its foe is out of reach")
  void reloads(
      final boolean held,
      final boolean loaded,
      final boolean canReload,
      final boolean foeInReach,
      final boolean reloads) {
    assertEquals(reloads, GunSidearm.reloads(held, loaded, canReload, foeInReach));
  }

  @ParameterizedTest(name = "hunting {0}, foe in reach {1}: {2}")
  @CsvSource({"true, false, false", "true, true, true", "false, false, true", "false, true, true"})
  @DisplayName("a reload is dropped when the hunt ends or the foe closes in")
  void drops(final boolean hunting, final boolean foeInReach, final boolean drops) {
    assertEquals(drops, GunSidearm.drops(hunting, foeInReach));
  }

  @ParameterizedTest(name = "main arm {0}: {1}")
  @CsvSource({"RIGHT, PISTOL_AIM_LEFT", "LEFT, PISTOL_AIM_RIGHT"})
  @DisplayName("the off-hand pistol is raised on the arm that is not the main one")
  void aim(final Arm mainArm, final HunterAction action) {
    assertEquals(action, GunSidearm.aim(mainArm));
  }

  @ParameterizedTest(name = "{0}, right arm {1}: {2}")
  @CsvSource({
    "shot, false, PISTOL_SHOT_LEFT",
    "shot, true, PISTOL_SHOT_RIGHT",
    "misfire, false, PISTOL_MISFIRE_LEFT",
    "prime, true, PISTOL_PRIME_RIGHT",
    "seat, false, PISTOL_SEAT_LEFT",
    "ram, true, PISTOL_RAM_RIGHT",
    "aim, false, PISTOL_AIM_LEFT",
    "clean, true, NONE"
  })
  @DisplayName("each piece of gunwork has a hunter pose, and cleaning has none")
  void pose(final String action, final boolean rightArm, final HunterAction pose) {
    assertEquals(pose, GunSidearm.pose(action, rightArm));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({
    "prime, true",
    "seat, true",
    "ram, true",
    "shot, false",
    "misfire, false",
    "aim, false"
  })
  @DisplayName("only the three reload steps hold a pose while they run")
  void reloadStep(final String action, final boolean step) {
    assertEquals(step, GunSidearm.reloadStep(action));
  }

  @ParameterizedTest(name = "raid round {0}, silver raid {1}: {2}")
  @CsvSource({
    "true, true, nightborn:silver_ball",
    "true, false, nightborn:iron_ball",
    "false, true, nightborn:iron_ball"
  })
  @DisplayName("a hunter loads silver only in a raid led by a veteran")
  void round(final boolean raidRound, final boolean silverRaid, final String round) {
    final HunterKit kit =
        new HunterKit(
            Optional.empty(),
            Identifier.of("nightborn", "silver_sword"),
            Optional.empty(),
            Optional.empty(),
            0,
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
            Optional.of(
                new KitPistol(
                    0.3333F,
                    6,
                    Identifier.of("nightborn", "iron_ball"),
                    raidRound
                        ? Optional.of(Identifier.of("nightborn", "silver_ball"))
                        : Optional.empty())),
            0,
            0.0,
            0.0);
    assertEquals(Optional.of(Identifier.of(round)), GunSidearm.round(kit, silverRaid));
  }

  @ParameterizedTest(name = "silver raid {0}")
  @CsvSource({"true", "false"})
  @DisplayName("a kit with no pistol has no round")
  void noPistolNoRound(final boolean silverRaid) {
    final HunterKit kit =
        new HunterKit(
            Optional.empty(),
            Identifier.of("nightborn", "hunting_knife"),
            Optional.empty(),
            Optional.empty(),
            0,
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
            0,
            0.0,
            0.0);
    assertEquals(Optional.empty(), GunSidearm.round(kit, silverRaid));
  }
}
