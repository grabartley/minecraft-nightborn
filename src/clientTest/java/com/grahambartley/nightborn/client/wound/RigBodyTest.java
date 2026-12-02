package com.grahambartley.nightborn.client.wound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.grahambartley.nightborn.dismember.BodyPart;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;

class RigBodyTest {

  static java.util.List<String> rigs() {
    return BakedRigs.MAIMABLE;
  }

  private static RigBody read(final String rig) throws IOException {
    return RigBody.CODEC
        .parse(
            JsonOps.INSTANCE,
            JsonParser.parseString(Files.readString(BakedRigs.RIG_BODIES.resolve(rig + ".json"))))
        .getOrThrow();
  }

  private static boolean under(final GeoBone bone, final String ancestor) {
    for (GeoBone at = bone.getParent(); at != null; at = at.getParent()) {
      if (at.getName().equals(ancestor)) {
        return true;
      }
    }
    return false;
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("rigs")
  @DisplayName("every rig that can lose a part maps all five parts to bones it really has")
  void mapsEveryPart(final String rig) throws IOException {
    final RigBody body = read(rig);
    final BakedGeoModel model = BakedRigs.load(rig);
    assertEquals(Set.of(BodyPart.values()), body.parts().keySet());
    body.parts()
        .values()
        .forEach(
            part -> {
              BakedRigs.bone(model, part.bone());
              BakedRigs.bone(model, part.wound());
              part.stump().ifPresent(stump -> BakedRigs.bone(model, stump));
              final GeoBone cut = BakedRigs.bone(model, part.cut());
              assertTrue(under(cut, part.bone()), part.cut() + " must sit inside " + part.bone());
              assertTrue(
                  !under(BakedRigs.bone(model, part.wound()), part.bone()),
                  part.wound() + " must stay on the body when " + part.bone() + " goes");
            });
  }

  static Stream<Arguments> limbPasses() {
    return rigs().stream()
        .flatMap(
            rig ->
                Stream.of(
                    Arguments.of(rig, LimbPass.of(LimbModel.SILVER, Set.copyOf(BodyPart.limbs()))),
                    Arguments.of(rig, LimbPass.of(LimbModel.REGROWING, Set.of(BodyPart.values()))),
                    Arguments.of(
                        rig,
                        new LimbPass(
                            LimbModel.REGROWING,
                            RegrowingLimbs.FLESH_SUFFIX,
                            Set.of(BodyPart.values())))));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @MethodSource("limbPasses")
  @DisplayName("every part a limb pass can draw has a piece that hangs from the rig's own joint")
  void limbsFit(final String rig, final LimbPass pass) throws IOException {
    final BakedGeoModel model = BakedRigs.load(rig);
    final String geo = pass.model().geo().getPath();
    final BakedGeoModel limbs =
        BakedRigs.load(
            geo.substring(
                BakedRigs.ENTITY_GEO.getFileName().toString().length() + "geo//".length(),
                geo.length() - ".geo.json".length()));
    read(rig).parts().entrySet().stream()
        .filter(entry -> pass.parts().contains(entry.getKey()))
        .forEach(
            entry -> {
              final GeoBone limb = BakedRigs.bone(model, entry.getValue().bone());
              final GeoBone worn =
                  BakedRigs.bone(limbs, pass.boneName(entry.getValue(), entry.getKey()));
              assertTrue(!worn.getCubes().isEmpty(), worn.getName());
              assertEquals(limb.getPivotX(), worn.getPivotX(), worn.getName());
              assertEquals(limb.getPivotY(), worn.getPivotY(), worn.getName());
              assertEquals(limb.getPivotZ(), worn.getPivotZ(), worn.getName());
            });
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("rigs")
  @DisplayName("every wound and cut piece of a rig has something to draw")
  void piecesHaveCubes(final String rig) throws IOException {
    final BakedGeoModel model = BakedRigs.load(rig);
    for (final RigPart part : read(rig).parts().values()) {
      assertTrue(!BakedRigs.bone(model, part.wound()).getCubes().isEmpty(), part.wound());
      assertTrue(
          BakedRigs.bone(model, part.cut()).getChildBones().stream()
              .anyMatch(end -> !end.getCubes().isEmpty()),
          part.cut());
    }
  }

  @ParameterizedTest(name = "{0} is owned by {1}")
  @CsvSource({
    "right_arm_stump, RIGHT_ARM",
    "head_cut, HEAD",
    "left_leg, LEFT_LEG",
    "body, ''",
    "right_arm_cut_end, ''"
  })
  @DisplayName("a bone belongs to the part that names it")
  void owner(final String bone, final String part) throws IOException {
    assertEquals(
        part.isEmpty() ? Optional.empty() : Optional.of(BodyPart.valueOf(part)),
        read("vampire_male").owner(bone).map(java.util.Map.Entry::getKey));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("rigs")
  @DisplayName("a rig names each of its wound bones once")
  void namesAreUnique(final String rig) throws IOException {
    final RigBody body = read(rig);
    final Set<String> names =
        body.parts().values().stream()
            .flatMap(part -> java.util.stream.Stream.of(part.bone(), part.wound(), part.cut()))
            .collect(Collectors.toSet());
    assertEquals(15, names.size());
  }
}
