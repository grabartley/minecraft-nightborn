package com.grahambartley.nightborn.dismember;

import java.util.Arrays;
import java.util.Optional;
import java.util.Set;

public final class RegrownClip {

  static final String HEAD = "regrown_head";

  private RegrownClip() {}

  public static Optional<String> of(final Set<BodyPart> regrown) {
    return Arrays.stream(BodyPart.values())
        .filter(regrown::contains)
        .findFirst()
        .map(RegrownClip::clip);
  }

  static String clip(final BodyPart part) {
    return part.limb() ? LimbClip.REGROWN.clip(part) : HEAD;
  }
}
