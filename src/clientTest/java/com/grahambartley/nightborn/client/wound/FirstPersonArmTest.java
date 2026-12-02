package com.grahambartley.nightborn.client.wound;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.dismember.BodyPart;
import java.util.List;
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
    return List.of(
            LimbPass.of(LimbModel.REGROWING, BodyParts.parse(bone)),
            new LimbPass(LimbModel.REGROWING, "_flesh", BodyParts.parse(flesh)))
        .stream()
        .filter(pass -> !pass.parts().isEmpty())
        .toList();
  }

  @ParameterizedTest(name = "silver [{0}], bone [{1}], flesh [{2}], arm {3} draws {4}")
  @CsvSource({
    "'', '', '', RIGHT_ARM, ''",
    "RIGHT_ARM, '', '', RIGHT_ARM, silver_limb:",
    "RIGHT_ARM, '', '', LEFT_ARM, ''",
    "'', RIGHT_ARM, '', RIGHT_ARM, regrowing_limb:",
    "'', LEFT_ARM RIGHT_ARM, LEFT_ARM, LEFT_ARM, regrowing_limb: regrowing_limb:_flesh",
    "'', LEFT_ARM RIGHT_ARM, LEFT_ARM, RIGHT_ARM, regrowing_limb:",
    "'', RIGHT_LEG, RIGHT_LEG, RIGHT_ARM, ''",
    "LEFT_ARM, RIGHT_ARM, RIGHT_ARM, LEFT_ARM, silver_limb:"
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

  @ParameterizedTest(name = "bone [{0}], arm {1}, main hand {2}, invisible {3} shows {4}")
  @CsvSource({
    "RIGHT_ARM, RIGHT_ARM, true, false, true",
    "RIGHT_ARM, RIGHT_ARM, false, false, false",
    "RIGHT_ARM, RIGHT_ARM, true, true, false",
    "RIGHT_ARM, LEFT_ARM, true, false, false",
    "'', RIGHT_ARM, true, false, false",
    "LEFT_ARM RIGHT_LEG, LEFT_ARM, true, false, true"
  })
  @DisplayName(
      "a regrowing arm shows in first person only as the main hand of a visible player, like an"
          + " empty hand")
  void showsRegrowing(
      final String bone,
      final BodyPart arm,
      final boolean mainHand,
      final boolean invisible,
      final boolean shown) {
    assertEquals(
        shown, FirstPersonArm.showsRegrowing(regrowing(bone, ""), arm, mainHand, invisible));
  }
}
