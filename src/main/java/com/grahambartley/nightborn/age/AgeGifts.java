package com.grahambartley.nightborn.age;

import com.grahambartley.nightborn.config.AgeSettings;
import com.grahambartley.nightborn.fight.Growth;

public record AgeGifts(double health, double damage, int bloodBar) {

  static final int SLOWEST_DRAIN_PERCENT = 90;
  public static final double FIST = 1.0;

  public static AgeGifts of(final int rank, final AgeSettings settings, final int bareHandDamage) {
    final int stages = Math.max(0, rank);
    final double blow = FIST + Math.max(0, bareHandDamage);
    return new AgeGifts(
        Growth.rounded(settings.vampireHealth(), settings.stageHealthPercent(), stages),
        Growth.compound(blow, settings.stageDamagePercent(), stages) - blow,
        stages * settings.stageBlood());
  }

  public static double drainShare(final int rank, final int slowerPercent) {
    final int slower =
        Math.min(SLOWEST_DRAIN_PERCENT, Math.max(0, rank) * Math.max(0, slowerPercent));
    return (100 - slower) / 100.0;
  }

  public double healthModifier(final double baseHealth, final double multiplier) {
    return health / (1.0 + Math.max(0.0, multiplier)) - baseHealth;
  }
}
