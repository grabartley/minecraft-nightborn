package com.grahambartley.nightborn.client.wound;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.dismember.BodyPart;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FirstPersonArmTest {

  private static List<LimbPass> silver(final String parts) {
    return parts.isBlank()
        ? List.of()
        : List.of(LimbPass.of(LimbModel.SILVER, BodyParts.parse(parts)));
  }

  private static List<LimbPass> regrowing(final String bone, final String flesh) {
    final Map<WoundLook, Set<BodyPart>> looks = new EnumMap<>(WoundLook.class);
    looks.put(WoundLook.BONE, BodyParts.parse(bone));
    looks.put(WoundLook.FLESH, BodyParts.parse(flesh));
    return RegrowingLimbs.passes(looks);
  }

  @ParameterizedTest(name = "silver [{0}], bone [{1}], flesh [{2}], arm {3} draws {4}")
  @CsvSource({
    "'', '', '', RIGHT_ARM, ''",
    "RIGHT_ARM, '', '', RIGHT_ARM, silver_limb:",
    "RIGHT_ARM, '', '', LEFT_ARM, ''",
    "'', RIGHT_ARM, '', RIGHT_ARM, regrowing_limb:",
    "'', RIGHT_ARM, LEFT_ARM, LEFT_ARM, regrowing_limb: regrowing_limb:_flesh",
    "'', RIGHT_ARM, LEFT_ARM, RIGHT_ARM, regrowing_limb:",
    "'', RIGHT_LEG, LEFT_LEG, RIGHT_ARM, ''",
    "LEFT_ARM, '', RIGHT_ARM, LEFT_ARM, silver_limb:"
  })
  @DisplayName(
      "a first person arm draws its silver limb, or else the bone and flesh it has grown so far")
  void passes(
      final String silver,
      final String bone,
      final String flesh,
      final BodyPart arm,
      final String drawn) {
    final List<String> names =
        FirstPersonArm.passes(silver(silver), regrowing(bone, flesh), arm).stream()
            .map(pass -> pass.model().name() + ":" + pass.suffix())
            .toList();

    assertEquals(drawn.isBlank() ? List.of() : List.of(drawn.split(" ")), names);
  }

  @ParameterizedTest(name = "bone [{0}], arm {1}, invisible {2}, scoping {3} shows {4}")
  @CsvSource({
    "RIGHT_ARM, RIGHT_ARM, false, false, true",
    "LEFT_ARM, LEFT_ARM, false, false, true",
    "RIGHT_ARM, RIGHT_ARM, true, false, false",
    "RIGHT_ARM, RIGHT_ARM, false, true, false",
    "RIGHT_ARM, LEFT_ARM, false, false, false",
    "'', RIGHT_ARM, false, false, false",
    "LEFT_ARM RIGHT_LEG, LEFT_ARM, false, false, true"
  })
  @DisplayName(
      "a regrowing arm shows in first person on either side, unless the player is invisible or"
          + " looking through a spyglass")
  void showsRegrowing(
      final String bone,
      final BodyPart arm,
      final boolean invisible,
      final boolean scoping,
      final boolean shown) {
    assertEquals(
        shown, FirstPersonArm.showsRegrowing(regrowing(bone, ""), arm, invisible, scoping));
  }
}
