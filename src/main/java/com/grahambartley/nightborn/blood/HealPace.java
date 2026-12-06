package com.grahambartley.nightborn.blood;

import com.grahambartley.nightborn.config.BloodSettings;

public enum HealPace {
  NONE,
  NORMAL,
  FAST;

  public record Paces(int healBlood, int fastHealBlood, int healTicks, int fastHealTicks) {

    public int fastFrom() {
      return Math.max(fastHealBlood, healBlood);
    }

    public static Paces of(final BloodSettings settings) {
      return new Paces(
          settings.healBlood(),
          settings.fastHealBlood(),
          settings.healTicks(),
          settings.fastHealTicks());
    }
  }

  public static HealPace of(final int blood, final Paces paces) {
    if (blood >= paces.fastFrom()) {
      return FAST;
    }
    return blood >= paces.healBlood() ? NORMAL : NONE;
  }

  public boolean mends() {
    return this != NONE;
  }

  public int ticks(final Paces paces, final double healingSpeed) {
    final int base = this == FAST ? paces.fastHealTicks() : paces.healTicks();
    return Math.max(1, (int) Math.round(base / (1.0 + Math.max(0.0, healingSpeed))));
  }
}
