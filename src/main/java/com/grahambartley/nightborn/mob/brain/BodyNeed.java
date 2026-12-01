package com.grahambartley.nightborn.mob.brain;

import com.grahambartley.nightborn.dismember.BodyPart;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

public enum BodyNeed {
  ARM(missing -> !missing.containsAll(List.of(BodyPart.LEFT_ARM, BodyPart.RIGHT_ARM))),
  ARMS(missing -> !missing.contains(BodyPart.LEFT_ARM) && !missing.contains(BodyPart.RIGHT_ARM)),
  LEGS(missing -> !missing.contains(BodyPart.LEFT_LEG) && !missing.contains(BodyPart.RIGHT_LEG)),
  HEAD(missing -> !missing.contains(BodyPart.HEAD));

  private final Predicate<Set<BodyPart>> met;

  BodyNeed(final Predicate<Set<BodyPart>> met) {
    this.met = met;
  }

  public String key() {
    return name().toLowerCase(Locale.ROOT);
  }

  public boolean met(final Set<BodyPart> missing) {
    return met.test(missing);
  }

  public static Optional<BodyNeed> byKey(final String key) {
    return Arrays.stream(values()).filter(need -> need.key().equals(key)).findFirst();
  }

  public static boolean allMet(final List<String> needs, final Set<BodyPart> missing) {
    return needs.stream().allMatch(key -> byKey(key).map(need -> need.met(missing)).orElse(false));
  }
}
