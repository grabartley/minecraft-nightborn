package com.grahambartley.nightborn.client.wound;

import com.grahambartley.nightborn.dismember.BodyPart;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

final class BodyParts {

  private BodyParts() {}

  static Set<BodyPart> parse(final String names) {
    return names.isBlank()
        ? EnumSet.noneOf(BodyPart.class)
        : Arrays.stream(names.split(" "))
            .map(BodyPart::valueOf)
            .collect(Collectors.toCollection(() -> EnumSet.noneOf(BodyPart.class)));
  }
}
