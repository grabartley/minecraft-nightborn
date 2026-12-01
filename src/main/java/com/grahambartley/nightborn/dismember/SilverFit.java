package com.grahambartley.nightborn.dismember;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.Arm;
import net.minecraft.util.math.random.Random;

public final class SilverFit {

  static final long LIMB_SALT = 31L;

  private SilverFit() {}

  public static Optional<BodyPart> fits(
      final BodyState body,
      final LimbKind kind,
      final Arm natural,
      final long now,
      final boolean vampire) {
    if (vampire) {
      return Optional.empty();
    }
    return kind.parts(natural).stream().filter(part -> closedWound(body, part, now)).findFirst();
  }

  public static Optional<BodyPart> takesOff(final BodyState body, final Arm natural) {
    return Stream.concat(LimbKind.ARM.parts(natural).stream(), LimbKind.LEG.parts(natural).stream())
        .filter(body::replaced)
        .findFirst();
  }

  public static Optional<BodyPart> mends(
      final BodyState body, final Arm natural, final long now, final boolean vampire) {
    if (vampire) {
      return Optional.empty();
    }
    return Stream.concat(LimbKind.ARM.parts(natural).stream(), LimbKind.LEG.parts(natural).stream())
        .filter(part -> closedWound(body, part, now))
        .findFirst();
  }

  public static List<BodyPart> campFitted(
      final BodyState body, final long now, final float chance, final long seed) {
    return BodyPart.limbs().stream()
        .filter(part -> closedWound(body, part, now))
        .filter(part -> campRoll(seed, part, body.parts().get(part).lostAt()) < chance)
        .toList();
  }

  static double campRoll(final long seed, final BodyPart part, final long lostAt) {
    return Random.create(seed ^ (lostAt * LIMB_SALT + part.ordinal())).nextDouble();
  }

  public static Optional<BodyPart> veteranLimb(
      final float chance, final double roll, final double pick) {
    if (roll >= chance) {
      return Optional.empty();
    }
    final List<BodyPart> limbs = BodyPart.limbs();
    return Optional.of(limbs.get(Math.min(limbs.size() - 1, (int) (pick * limbs.size()))));
  }

  public static boolean silverStrike(final BodyState body, final Arm natural) {
    return body.replaced(BodyPart.arm(HandRules.mainArm(natural, body)));
  }

  static boolean closedWound(final BodyState body, final BodyPart part, final long now) {
    return body.missing(part) && !body.parts().get(part).bleeding(now);
  }
}
