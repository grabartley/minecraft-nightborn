package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.mob.ShippedClips;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class RegrownClipTest {

  private static Set<BodyPart> parts(final String names) {
    return names.isBlank()
        ? EnumSet.noneOf(BodyPart.class)
        : Arrays.stream(names.split(" "))
            .map(BodyPart::valueOf)
            .collect(Collectors.toCollection(() -> EnumSet.noneOf(BodyPart.class)));
  }

  @ParameterizedTest(name = "regrown [{0}]: {1}")
  @CsvSource({
    "'', ''",
    "HEAD, regrown_head",
    "RIGHT_ARM, regrown_arm_right",
    "LEFT_ARM, regrown_arm_left",
    "RIGHT_LEG, regrown_leg_right",
    "LEFT_LEG, regrown_leg_left",
    "LEFT_LEG RIGHT_ARM, regrown_arm_right",
    "LEFT_LEG LEFT_ARM RIGHT_LEG RIGHT_ARM HEAD, regrown_head"
  })
  @DisplayName("one clip plays for what came back, the head before an arm and an arm before a leg")
  void of(final String regrown, final String clip) {
    assertEquals(
        clip.isEmpty() ? Optional.empty() : Optional.of(clip), RegrownClip.of(parts(regrown)));
  }

  static Stream<Arguments> shipped() {
    return Stream.of("vampire", "vampire_lord", "player")
        .flatMap(rig -> Arrays.stream(BodyPart.values()).map(part -> Arguments.of(rig, part)));
  }

  @ParameterizedTest(name = "{0} rig: {1}")
  @MethodSource("shipped")
  @DisplayName("every rig that can regrow a part ships the clip for it")
  void ships(final String rig, final BodyPart part) {
    final String clip = RegrownClip.clip(part);
    assertTrue(ShippedClips.of(rig).contains(clip), clip);
    assertTrue(ShippedClips.seconds(rig, clip) > 0.0, clip);
  }
}
