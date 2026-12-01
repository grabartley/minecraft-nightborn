package com.grahambartley.nightborn.dismember;

import java.util.EnumSet;
import java.util.Set;
import net.minecraft.util.Arm;

public final class LimbLosses {

  private LimbLosses() {}

  public static Set<LimbLoss> of(final BodyState body, final Arm natural, final boolean flying) {
    final Set<LimbLoss> losses = EnumSet.noneOf(LimbLoss.class);
    if (!flying && (body.missing(BodyPart.RIGHT_LEG) || body.missing(BodyPart.LEFT_LEG))) {
      losses.add(LimbLoss.ONE_LEG);
    }
    if (!HandRules.anyArm(body)) {
      losses.add(LimbLoss.BOTH_ARMS);
    } else if (HandRules.fightsOffHand(natural, body)) {
      losses.add(LimbLoss.MAIN_ARM);
    } else if (!HandRules.bothArms(body)) {
      losses.add(LimbLoss.OFF_ARM);
    }
    return losses;
  }
}
