package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.gun.GunItems;
import java.util.List;
import java.util.Optional;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunSidearmTest {

  @ParameterizedTest(name = "held {0}, loaded {1}, can reload {2}, foe pressing {3}: {4}")
  @CsvSource({
    "true, false, true, false, true",
    "true, false, true, true, false",
    "true, true, true, false, false",
    "true, false, false, false, false",
    "false, false, true, false, false"
  })
  @DisplayName("a hunter reloads an empty pistol only while its foe is not pressing it")
  void reloads(
      final boolean held,
      final boolean loaded,
      final boolean canReload,
      final boolean foeInReach,
      final boolean reloads) {
    assertEquals(reloads, GunSidearm.reloads(held, loaded, canReload, foeInReach));
  }

  @ParameterizedTest(name = "hunting {0}, foe pressing {1}: {2}")
  @CsvSource({"true, false, false", "true, true, true", "false, false, true", "false, true, true"})
  @DisplayName("a reload is dropped when the hunt ends or the foe presses in")
  void drops(final boolean hunting, final boolean foeInReach, final boolean drops) {
    assertEquals(drops, GunSidearm.drops(hunting, foeInReach));
  }

  @ParameterizedTest(name = "main arm {0}: {1}")
  @CsvSource({"RIGHT, PISTOL_AIM_LEFT", "LEFT, PISTOL_AIM_RIGHT"})
  @DisplayName("the off-hand gun is raised on the arm that is not the main one, with its own clip")
  void aim(final Arm mainArm, final HunterAction action) {
    assertEquals(action, GunSidearm.aim(new ItemStack(GunItems.WHEELLOCK_PISTOL), mainArm));
  }

  @ParameterizedTest(name = "main arm {0}")
  @CsvSource({"RIGHT", "LEFT"})
  @DisplayName("nothing is raised without a gun")
  void noGunNoAim(final Arm mainArm) {
    assertEquals(HunterAction.NONE, GunSidearm.aim(new ItemStack(Items.STICK), mainArm));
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
                new KitGun(
                    Identifier.of("nightborn", "wheellock_pistol"),
                    0.3333F,
                    6,
                    Identifier.of("nightborn", "iron_ball"),
                    raidRound
                        ? Optional.of(Identifier.of("nightborn", "silver_ball"))
                        : Optional.empty())),
            0,
            0.0,
            0.0);
    assertEquals(Optional.of(Identifier.of(round)), GunSidearm.round(kit, false, silverRaid));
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
    assertEquals(Optional.empty(), GunSidearm.round(kit, false, silverRaid));
    assertEquals(Optional.empty(), GunSidearm.round(kit, true, silverRaid));
  }

  @ParameterizedTest(name = "musketoon {0}, silver raid {1}: {2}")
  @CsvSource({
    "true, true, nightborn:silver_shot",
    "true, false, nightborn:iron_shot",
    "false, true, nightborn:silver_ball",
    "false, false, nightborn:iron_ball"
  })
  @DisplayName("a hunter loads the rounds of the gun its belt carries")
  void roundOfTheCarriedGun(final boolean musketoon, final boolean silverRaid, final String round) {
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
                new KitGun(
                    Identifier.of("nightborn", "wheellock_pistol"),
                    0.3333F,
                    6,
                    Identifier.of("nightborn", "iron_ball"),
                    Optional.of(Identifier.of("nightborn", "silver_ball")))),
            0,
            0.0,
            0.0,
            List.of(),
            Optional.empty(),
            Optional.of(
                new KitGun(
                    Identifier.of("nightborn", "musketoon"),
                    0.25F,
                    4,
                    Identifier.of("nightborn", "iron_shot"),
                    Optional.of(Identifier.of("nightborn", "silver_shot")))));
    assertEquals(Optional.of(Identifier.of(round)), GunSidearm.round(kit, musketoon, silverRaid));
  }

  @ParameterizedTest(name = "musketoon {0}, loaded {1}: slung {2}")
  @CsvSource({
    "true, true, true",
    "true, false, false",
    "false, true, false",
    "false, false, false"
  })
  @DisplayName("only a loaded musketoon rides on the back; an empty one is held to reload")
  void slung(final boolean musketoon, final boolean loaded, final boolean slung) {
    assertEquals(slung, GunSidearm.slung(musketoon, loaded));
  }
}
