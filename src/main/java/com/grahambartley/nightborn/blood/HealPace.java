package com.grahambartley.nightborn.blood;

import com.grahambartley.nightborn.config.BloodSettings;

public enum HealPace {
  NONE,
  NORMAL,
  FAST;

  static final int TICKS_PER_SECOND = 20;

  public record Paces(int healBlood, int fastHealBlood, int healTicks, int fastHealTicks) {

    public static Paces of(final BloodSettings settings) {
      return new Paces(
          settings.healBlood(),
          settings.fastHealBlood(),
          settings.healTicks(),
          settings.fastHealTicks());
    }
  }

  public static HealPace of(final int blood, final Paces paces) {
    if (blood >= Math.max(paces.fastHealBlood(), paces.healBlood())) {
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

  public static boolean paused(final int ticksSinceHurt, final int pauseSeconds) {
    return ticksSinceHurt < pauseSeconds * TICKS_PER_SECOND;
  }
}
