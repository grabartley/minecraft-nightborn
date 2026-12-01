package com.grahambartley.nightborn.client.wound;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.dismember.BodyPart;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RigBoneRuleTest {

  static final RigBody BODY =
      new RigBody(
          Map.of(
              BodyPart.HEAD,
              new RigPart(
                  "head", Optional.empty(), "head_wound", "head_cut", Optional.empty(), List.of()),
              BodyPart.RIGHT_ARM,
              new RigPart(
                  "right_arm",
                  Optional.of("right_arm_stump"),
                  "right_arm_wound",
                  "right_arm_cut",
                  Optional.empty(),
                  List.of())));

  private static Set<BodyPart> parts(final String names) {
    return names.isBlank()
        ? EnumSet.noneOf(BodyPart.class)
        : Arrays.stream(names.split(" "))
            .map(BodyPart::valueOf)
            .collect(Collectors.toCollection(() -> EnumSet.noneOf(BodyPart.class)));
  }

  @ParameterizedTest(name = "lost [{0}], silver [{1}], bone {2}: {3}")
  @CsvSource({
    "'', '', body, ALL",
    "'', '', right_arm, ALL",
    "'', '', right_arm_stump, SKIP",
    "'', '', right_arm_wound, SKIP",
    "'', '', right_arm_cut, SKIP",
    "'', '', head_cut, SKIP",
    "RIGHT_ARM, '', right_arm, SKIP",
    "RIGHT_ARM, '', right_arm_stump, ALL",
    "RIGHT_ARM, '', right_arm_wound, SKIP",
    "RIGHT_ARM, '', right_arm_cut, SKIP",
    "RIGHT_ARM, '', head, ALL",
    "HEAD, '', head, SKIP",
    "HEAD, '', head_wound, SKIP",
    "HEAD RIGHT_ARM, '', armor_body, ALL",
    "'', RIGHT_ARM, right_arm, CHILDREN",
    "'', RIGHT_ARM, right_arm_stump, SKIP",
    "'', RIGHT_ARM, right_arm_wound, SKIP",
    "'', RIGHT_ARM, head, ALL"
  })
  @DisplayName(
      "the body pass hides lost parts and every wound piece, shows a lost part's stump, and"
          + " keeps only the children of a silver part")
  void body(final String lost, final String silver, final String bone, final RigDraw expected) {
    assertEquals(expected, RigBoneRule.body(BODY, parts(lost), parts(silver), bone));
  }

  @ParameterizedTest(name = "drawing [{0}], bone {1}: {2}")
  @CsvSource({
    "RIGHT_ARM, right_arm, ALL",
    "RIGHT_ARM, right_arm_stump, SKIP",
    "RIGHT_ARM, right_arm_wound, SKIP",
    "RIGHT_ARM, right_arm_cut, SKIP",
    "RIGHT_ARM, head, CHILDREN",
    "RIGHT_ARM, body, CHILDREN",
    "RIGHT_ARM, item_right, CHILDREN",
    "'', right_arm, CHILDREN"
  })
  @DisplayName("the silver pass draws only the bones of the silver parts it was given")
  void silver(final String drawn, final String bone, final RigDraw expected) {
    assertEquals(expected, RigBoneRule.silver(BODY, parts(drawn), bone));
  }

  @ParameterizedTest(name = "drawing [{0}], bone {1}: {2}")
  @CsvSource({
    "RIGHT_ARM, right_arm_wound, ALL",
    "RIGHT_ARM, right_arm, SKIP",
    "RIGHT_ARM, right_arm_stump, SKIP",
    "RIGHT_ARM, head_wound, SKIP",
    "RIGHT_ARM, head, CHILDREN",
    "RIGHT_ARM, body, CHILDREN",
    "RIGHT_ARM, root, CHILDREN",
    "HEAD, head_wound, ALL",
    "HEAD, head_cut, SKIP",
    "'', right_arm_wound, SKIP"
  })
  @DisplayName("the wound pass draws only the wound pieces of the parts it was given")
  void wound(final String drawn, final String bone, final RigDraw expected) {
    assertEquals(expected, RigBoneRule.wound(BODY, parts(drawn), bone));
  }

  @ParameterizedTest(name = "lost [{0}], silver [{1}], bone {2}: {3}")
  @CsvSource({
    "'', '', right_shin, ALL",
    "RIGHT_LEG, '', right_shin, SKIP",
    "'', RIGHT_LEG, right_shin, CHILDREN",
    "'', RIGHT_LEG, right_leg, CHILDREN"
  })
  @DisplayName("a limb's lower joint is drawn, lost and replaced together with the limb")
  void joints(final String lost, final String silver, final String bone, final RigDraw expected) {
    final RigBody bending =
        new RigBody(
            Map.of(
                BodyPart.RIGHT_LEG,
                new RigPart(
                    "right_leg",
                    Optional.of("right_leg_stump"),
                    "right_leg_wound",
                    "right_leg_cut",
                    Optional.empty(),
                    List.of("right_shin"))));
    assertEquals(expected, RigBoneRule.body(bending, parts(lost), parts(silver), bone));
    assertEquals(RigDraw.SKIP, RigBoneRule.silver(bending, parts(silver), "right_shin"));
    assertEquals(RigDraw.SKIP, RigBoneRule.wound(bending, parts(lost), "right_shin"));
  }
}
