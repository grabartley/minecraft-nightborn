package com.grahambartley.nightborn.mob.look;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonPrimitive;
import com.grahambartley.nightborn.clothing.ClothingCut;
import com.mojang.serialization.JsonOps;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class VampireRigTest {

  @ParameterizedTest(name = "{0} reads as {1} and wears the {2} cut")
  @CsvSource({
    "male, MALE, MALE",
    "female, FEMALE, FEMALE",
    "lord, LORD, MALE",
    "eldest_male, ELDEST_MALE, MALE"
  })
  @DisplayName("a rig reads from data and fits clothing of its own cut")
  void readsAndFits(final String id, final VampireRig rig, final ClothingCut cut) {
    assertEquals(rig, VampireRig.CODEC.parse(JsonOps.INSTANCE, new JsonPrimitive(id)).getOrThrow());
    assertEquals(cut, rig.cut());
    assertEquals(id, rig.asString());
  }

  @ParameterizedTest(name = "slim={0} -> {1}")
  @CsvSource({"true, FEMALE", "false, MALE"})
  @DisplayName("a slim player skin speaks with the female rig's voice, a wide one with the male")
  void ofSkin(final boolean slim, final VampireRig rig) {
    assertEquals(rig, VampireRig.ofSkin(slim));
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(VampireRig.class)
  @DisplayName("every rig's model, eye glow and clips ship with the mod")
  void artShips(final VampireRig rig) {
    assertTrue(Files.exists(asset("src/client/resources/assets", rig.geo())), rig.geo().toString());
    assertTrue(Files.exists(asset("src/main/resources/assets", rig.eyes())), rig.eyes().toString());
    assertTrue(
        Files.exists(asset("src/client/resources/assets", rig.clips())), rig.clips().toString());
  }

  @ParameterizedTest(name = "{0} shares the household clips: {1}")
  @CsvSource({"MALE, true", "FEMALE, true", "LORD, false", "ELDEST_MALE, false"})
  @DisplayName("household rigs share one clip file and only they are common")
  void sharesClips(final VampireRig rig, final boolean common) {
    assertEquals(common, rig.clips().equals(VampireRig.sharedClips()));
    assertEquals(common, VampireRig.COMMON.contains(rig));
  }

  @ParameterizedTest(name = "{0} is an Eldest rig: {1}")
  @CsvSource({"MALE, false", "FEMALE, false", "LORD, false", "ELDEST_MALE, true"})
  @DisplayName("the Eldest is always a man, with a rig and clip file of his own")
  void eldestRigs(final VampireRig rig, final boolean eldest) {
    assertEquals(eldest, VampireRig.ELDEST.contains(rig));
    assertEquals(eldest, rig.clips().equals(VampireRig.ELDEST_MALE.clips()));
  }

  @ParameterizedTest(name = "{0} rolled {1} is {2}")
  @CsvSource({
    "FEMALE, 0.0, 0.7",
    "FEMALE, 0.5, 1.0",
    "FEMALE, 1.0, 1.3",
    "FEMALE, -1.0, 0.7",
    "FEMALE, 2.0, 1.3",
    "MALE, 0.0, 1.0",
    "MALE, 1.0, 1.0"
  })
  @DisplayName("each body rolls its bust between its rig's smallest and largest")
  void rollsBustWithinRange(final VampireRig rig, final double roll, final float bust) {
    assertEquals(bust, rig.bust(roll), 1.0E-6F);
  }

  @ParameterizedTest(name = "{0} middle is {1}")
  @CsvSource({"FEMALE, 1.0", "MALE, 1.0"})
  @DisplayName("each rig's middle bust sits halfway between its smallest and largest")
  void middleBustIsHalfway(final VampireRig rig, final float middle) {
    assertEquals(middle, rig.middleBust(), 1.0E-6F);
  }

  @ParameterizedTest(name = "{0} {1} fits to {2}")
  @CsvSource({"FEMALE, 0.1, 0.7", "FEMALE, 1.1, 1.1", "FEMALE, 9.0, 1.3", "MALE, 1.2, 1.0"})
  @DisplayName("a bust outside the rig's range is brought back into it")
  void fitsBustToRange(final VampireRig rig, final float bust, final float fitted) {
    assertEquals(fitted, rig.fitBust(bust), 1.0E-6F);
  }

  private static Path asset(final String root, final Identifier id) {
    return Path.of(root).resolve(id.getNamespace()).resolve(id.getPath());
  }

  @ParameterizedTest(name = "{0} blazing {1}: its own rage glow {2}")
  @CsvSource({
    "ELDEST_MALE, true, true",
    "ELDEST_MALE, false, false",
    "LORD, true, false",
    "MALE, true, false",
    "FEMALE, false, false"
  })
  @DisplayName("only the Eldest swaps to a stronger glow when its eyes blaze, and the art ships")
  void blazingEyes(final VampireRig rig, final boolean blazing, final boolean swaps) {
    assertEquals(swaps, !rig.eyes(blazing).equals(rig.eyes()));
    assertTrue(
        Files.exists(asset("src/main/resources/assets", rig.eyes(blazing))),
        rig.eyes(blazing).toString());
  }

  @ParameterizedTest(name = "{0} reads {1}")
  @CsvSource({
    "MALE, vampire",
    "FEMALE, vampire",
    "LORD, vampire_lord vampire",
    "ELDEST_MALE, vampire_eldest vampire"
  })
  @DisplayName("a rig reads its own clips first, then the clips every rig falls back to")
  void readsItsClipFiles(final VampireRig rig, final String files) {
    assertEquals(
        Arrays.stream(files.split(" "))
            .map(
                name -> Identifier.of("nightborn", "animations/entity/" + name + ".animation.json"))
            .toList(),
        rig.clipFiles());
  }
}
