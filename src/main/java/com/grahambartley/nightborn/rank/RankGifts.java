package com.grahambartley.nightborn.rank;

import com.grahambartley.nightborn.config.SkillSettings;
import com.grahambartley.nightborn.fight.Growth;

public record RankGifts(double health, float vampireDamage) {

  public static RankGifts of(final int rank, final SkillSettings settings) {
    final int above = Math.max(0, rank);
    return new RankGifts(
        Growth.rounded(settings.hunterHealth(), settings.rankHealthPercent(), above),
        above * settings.rankDamageTenths() / 10.0F);
  }

  public double healthModifier(final double baseHealth, final boolean vampire) {
    return vampire ? 0.0 : health - baseHealth;
  }

  public float against(final boolean vampire) {
    return vampire ? vampireDamage : 0.0F;
  }
}
