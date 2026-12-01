package com.grahambartley.nightborn.dismember;

public final class SilverArmStrike {

  private SilverArmStrike() {}

  public static float bonus(
      final boolean vampire,
      final boolean silverArm,
      final boolean silverWeapon,
      final float silverDamage,
      final float armBonus) {
    if (!vampire || !silverArm) {
      return 0.0F;
    }
    return (silverWeapon ? 0.0F : silverDamage) + armBonus;
  }
}
