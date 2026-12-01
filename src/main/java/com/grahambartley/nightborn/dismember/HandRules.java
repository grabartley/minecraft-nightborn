package com.grahambartley.nightborn.dismember;

import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.UseAction;

public final class HandRules {

  private HandRules() {}

  public static Arm mainArm(final Arm natural, final BodyState body) {
    return fightsOffHand(natural, body) ? natural.getOpposite() : natural;
  }

  public static boolean fightsOffHand(final Arm natural, final BodyState body) {
    return body.missing(BodyPart.arm(natural))
        && !body.missing(BodyPart.arm(natural.getOpposite()));
  }

  public static boolean bothArms(final BodyState body) {
    return !body.missing(BodyPart.RIGHT_ARM) && !body.missing(BodyPart.LEFT_ARM);
  }

  public static boolean anyArm(final BodyState body) {
    return !body.missing(BodyPart.RIGHT_ARM) || !body.missing(BodyPart.LEFT_ARM);
  }

  public static Hand handOn(final Arm natural, final BodyState body, final BodyPart arm) {
    return arm == BodyPart.arm(mainArm(natural, body)) ? Hand.MAIN_HAND : Hand.OFF_HAND;
  }

  public static boolean wields(final BodyState body, final boolean twoHanded) {
    return twoHanded ? bothArms(body) : anyArm(body);
  }

  public static boolean mayUse(
      final BodyState body, final boolean twoHanded, final UseAction action) {
    return wields(body, twoHanded) || action == UseAction.EAT || action == UseAction.DRINK;
  }
}
