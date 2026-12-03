package com.grahambartley.nightborn.blood;

import com.grahambartley.nightborn.age.AgeGifts;
import com.grahambartley.nightborn.age.StageRanks;
import com.grahambartley.nightborn.clothing.WornAttributes;
import com.grahambartley.nightborn.config.NightbornConfig;
import net.minecraft.entity.LivingEntity;

public final class BloodDrain {

  private BloodDrain() {}

  public static double rate(final LivingEntity vampire, final NightbornConfig config) {
    return WornAttributes.value(vampire, WornAttributes.BLOOD_DRAIN)
        * AgeGifts.drainShare(StageRanks.of(vampire), config.age().stageDrainSlower());
  }

  public static float actionCost(
      final LivingEntity vampire, final float exhaustion, final NightbornConfig config) {
    return actionCost(exhaustion, config.blood().actionDrainPercent(), rate(vampire, config));
  }

  public static float actionCost(
      final float exhaustion, final int actionPercent, final double drainRate) {
    return (float)
        (exhaustion
            * Math.max(0, actionPercent)
            / 100.0
            * Math.max(BloodMetabolism.MIN_RATE, drainRate));
  }
}
