package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.util.Arm;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LimbLossesTest {

  @ParameterizedTest(name = "lost {0}, {1}-handed, flying {2}: {3}")
  @CsvSource({
    "'', RIGHT, false, ''",
    "RIGHT_LEG, RIGHT, false, ONE_LEG",
    "LEFT_LEG, LEFT, false, ONE_LEG",
    "RIGHT_LEG, RIGHT, true, ''",
    "RIGHT_ARM, RIGHT, false, MAIN_ARM",
    "LEFT_ARM, RIGHT, false, OFF_ARM",
    "LEFT_ARM, LEFT, false, MAIN_ARM",
    "RIGHT_ARM, LEFT, false, OFF_ARM",
    "RIGHT_ARM LEFT_ARM, RIGHT, false, BOTH_ARMS",
    "RIGHT_ARM LEFT_ARM LEFT_LEG, RIGHT, true, BOTH_ARMS",
    "RIGHT_ARM LEFT_LEG, RIGHT, true, MAIN_ARM",
    "RIGHT_ARM LEFT_LEG, RIGHT, false, ONE_LEG MAIN_ARM",
    "RIGHT_LEG*, RIGHT, false, SILVER_LEG",
    "RIGHT_LEG* LEFT_LEG*, RIGHT, false, SILVER_LEG",
    "RIGHT_LEG*, RIGHT, true, ''",
    "RIGHT_ARM*, RIGHT, false, SILVER_ARM",
    "LEFT_ARM*, RIGHT, false, ''",
    "LEFT_ARM*, LEFT, false, SILVER_ARM",
    "RIGHT_ARM LEFT_ARM*, RIGHT, false, MAIN_ARM SILVER_ARM",
    "RIGHT_ARM* LEFT_LEG, RIGHT, false, ONE_LEG SILVER_ARM",
    "RIGHT_LEG LEFT_LEG, RIGHT, false, BOTH_LEGS",
    "RIGHT_LEG LEFT_LEG, RIGHT, true, ''",
    "RIGHT_LEG LEFT_LEG LEFT_ARM, RIGHT, false, BOTH_LEGS CRAWL_ONE_ARM OFF_ARM",
    "RIGHT_LEG LEFT_LEG RIGHT_ARM LEFT_ARM, RIGHT, false, BOTH_LEGS CRAWL_NO_ARMS BOTH_ARMS",
    "RIGHT_LEG LEFT_LEG*, RIGHT, false, ONE_LEG SILVER_LEG"
  })
  @DisplayName(
      "a lost leg slows a body on the ground, a lost sword arm moves the fight across, and silver costs a little")
  void losses(final String lost, final Arm natural, final boolean flying, final String expected) {
    assertEquals(losses(expected), LimbLosses.of(body(lost), natural, flying));
  }

  static BodyState body(final String lost) {
    BodyState body = BodyState.WHOLE;
    for (final String part : lost.split(" ")) {
      if (part.endsWith("*")) {
        body = body.fit(BodyPart.valueOf(part.substring(0, part.length() - 1)), 0L);
      } else if (!part.isEmpty()) {
        body = body.cut(BodyPart.valueOf(part), 0L, 0);
      }
    }
    return body;
  }

  private static Set<LimbLoss> losses(final String names) {
    return Arrays.stream(names.split(" "))
        .filter(name -> !name.isEmpty())
        .map(LimbLoss::valueOf)
        .collect(Collectors.toCollection(() -> EnumSet.noneOf(LimbLoss.class)));
  }
}
