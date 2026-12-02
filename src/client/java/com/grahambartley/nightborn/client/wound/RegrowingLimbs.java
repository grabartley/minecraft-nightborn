package com.grahambartley.nightborn.client.wound;

import com.grahambartley.nightborn.dismember.BodyPart;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

public final class RegrowingLimbs {

  static final String FLESH_SUFFIX = "_flesh";

  private RegrowingLimbs() {}

  public static List<LimbPass> passes(final Map<WoundLook, Set<BodyPart>> looks) {
    final Set<BodyPart> flesh = looks.getOrDefault(WoundLook.FLESH, Set.of());
    final Set<BodyPart> bone = EnumSet.noneOf(BodyPart.class);
    bone.addAll(looks.getOrDefault(WoundLook.BONE, Set.of()));
    bone.addAll(flesh);
    return Stream.of(
            LimbPass.of(LimbModel.REGROWING, bone),
            new LimbPass(LimbModel.REGROWING, FLESH_SUFFIX, flesh))
        .filter(pass -> !pass.parts().isEmpty())
        .toList();
  }
}
