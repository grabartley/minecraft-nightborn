package com.grahambartley.nightborn.mob.brain;

import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.BodyState;
import com.grahambartley.nightborn.dismember.HandRules;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;

public enum BodyNeed {
  ARM(HandRules::anyArm),
  ARMS(HandRules::bothArms),
  LEGS(body -> !body.legLost()),
  HEAD(body -> !body.missing(BodyPart.HEAD));

  private final Predicate<BodyState> met;

  BodyNeed(final Predicate<BodyState> met) {
    this.met = met;
  }

  public String key() {
    return name().toLowerCase(Locale.ROOT);
  }

  public boolean met(final BodyState body) {
    return met.test(body);
  }

  public static Optional<BodyNeed> byKey(final String key) {
    return Arrays.stream(values()).filter(need -> need.key().equals(key)).findFirst();
  }

  public static boolean allMet(final List<String> needs, final BodyState body) {
    return needs.stream().allMatch(key -> byKey(key).map(need -> need.met(body)).orElse(false));
  }
}
