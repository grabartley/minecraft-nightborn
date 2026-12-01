package com.grahambartley.nightborn.dismember;

import java.util.List;
import java.util.Optional;
import net.minecraft.util.Arm;

public enum LimbKind {
  ARM,
  LEG;

  public List<BodyPart> parts(final Arm natural) {
    final boolean right = natural == Arm.RIGHT;
    return this == ARM
        ? List.of(BodyPart.arm(right), BodyPart.arm(!right))
        : List.of(BodyPart.leg(right), BodyPart.leg(!right));
  }

  public static Optional<LimbKind> of(final BodyPart part) {
    return switch (part) {
      case RIGHT_ARM, LEFT_ARM -> Optional.of(ARM);
      case RIGHT_LEG, LEFT_LEG -> Optional.of(LEG);
      case HEAD -> Optional.empty();
    };
  }
}
