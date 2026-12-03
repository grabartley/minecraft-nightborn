package com.grahambartley.nightborn.feeding;

import net.minecraft.util.math.MathHelper;

public final class StruggleRules {

  static final float REFERENCE_HEALTH = 20.0F;
  static final float MOST_SIZE = 2.0F;
  static final float LEAST_VIGOUR = 0.5F;
  static final int TICKS_PER_SECOND = 20;
  static final int BREAK_CURVE = 3;
  static final int SHOWN_STEP = 5;

  private StruggleRules() {}

  public static float strength(
      final float health,
      final float maxHealth,
      final double biteResistance,
      final double biteEscape,
      final double victimStruggle,
      final int feeblePercent) {
    if (maxHealth <= 0.0F || health <= 0.0F) {
      return 0.0F;
    }
    final float size = Math.min(MOST_SIZE, maxHealth / REFERENCE_HEALTH);
    final float vigour =
        LEAST_VIGOUR + (1.0F - LEAST_VIGOUR) * Math.min(health, maxHealth) / maxHealth;
    final double resisting = 1.0 + BiteResistance.clamp(biteResistance);
    return (float)
        (size
            * vigour
            * resisting
            * Math.max(0.0, biteEscape)
            * MathHelper.clamp(victimStruggle, 0.0, 1.0)
            * feeblePercent
            / 100.0);
  }

  public static boolean canStruggle(
      final boolean finisher, final boolean quarryStruggles, final boolean helpless) {
    return !finisher && quarryStruggles && !helpless;
  }

  public static int feeblePercent(final boolean feeble, final int feebleStrugglePercent) {
    return feeble ? feebleStrugglePercent : 100;
  }

  public static float push(final int strugglePush, final float strength) {
    return strugglePush / 100.0F * Math.max(0.0F, strength);
  }

  public static float gripPerTick(
      final int gripPerSecond, final int stageGripPercent, final int stage) {
    final float perSecond =
        gripPerSecond / 100.0F * (1.0F + stageGripPercent / 100.0F * Math.max(0, stage));
    return Math.min(1.0F, perSecond / TICKS_PER_SECOND);
  }

  public static boolean npcPresses(final float roll, final int pressesPerSecond) {
    return roll < pressesPerSecond / (float) TICKS_PER_SECOND;
  }

  public static float breakChance(final float fill) {
    return (float) Math.pow(MathHelper.clamp(fill, 0.0F, 1.0F), BREAK_CURVE);
  }

  public static int shownPercent(final float fill) {
    return Math.round(MathHelper.clamp(fill, 0.0F, 1.0F) * 100.0F / SHOWN_STEP) * SHOWN_STEP;
  }

  public static boolean breaks(final float roll, final float fill) {
    return roll < breakChance(fill);
  }
}
