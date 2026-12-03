package com.grahambartley.nightborn.config;

import java.util.List;

public record CoreSettings(
    int bareHandDamage,
    int strikeTicks,
    int strikeHealPercent,
    int regainDelaySeconds,
    int regainHealthTenths,
    int regainHealthPerBlood,
    int nightSpeed,
    int nightJump,
    int levitationDrainSeconds,
    int batDrainSeconds,
    int batSprintDrainSeconds,
    int batHeavyDamage) {

  static final String SECTION = "core";

  public static final IntSetting BARE_HAND_DAMAGE =
      new IntSetting(SECTION, "bareHandDamage", 3, 0, 20, c -> c.core().bareHandDamage());
  public static final IntSetting STRIKE_TICKS =
      new IntSetting(SECTION, "strikeTicks", 16, 4, 40, c -> c.core().strikeTicks());
  public static final IntSetting STRIKE_HEAL_PERCENT =
      new IntSetting(SECTION, "strikeHealPercent", 30, 0, 100, c -> c.core().strikeHealPercent());
  public static final IntSetting REGAIN_DELAY_SECONDS =
      new IntSetting(SECTION, "regainDelaySeconds", 3, 0, 60, c -> c.core().regainDelaySeconds());
  public static final IntSetting REGAIN_HEALTH_TENTHS =
      new IntSetting(SECTION, "regainHealthTenths", 10, 0, 100, c -> c.core().regainHealthTenths());
  public static final IntSetting REGAIN_HEALTH_PER_BLOOD =
      new IntSetting(
          SECTION, "regainHealthPerBlood", 6, 1, 60, c -> c.core().regainHealthPerBlood());
  public static final IntSetting NIGHT_SPEED =
      new IntSetting(SECTION, "nightSpeed", 20, 0, 100, c -> c.core().nightSpeed());
  public static final IntSetting NIGHT_JUMP =
      new IntSetting(SECTION, "nightJump", 20, 0, 100, c -> c.core().nightJump());
  public static final IntSetting LEVITATION_DRAIN_SECONDS =
      new IntSetting(
          SECTION, "levitationDrainSeconds", 120, 1, 600, c -> c.core().levitationDrainSeconds());
  public static final IntSetting BAT_DRAIN_SECONDS =
      new IntSetting(SECTION, "batDrainSeconds", 30, 1, 600, c -> c.core().batDrainSeconds());
  public static final IntSetting BAT_SPRINT_DRAIN_SECONDS =
      new IntSetting(
          SECTION, "batSprintDrainSeconds", 15, 1, 600, c -> c.core().batSprintDrainSeconds());
  public static final IntSetting BAT_HEAVY_DAMAGE =
      new IntSetting(SECTION, "batHeavyDamage", 6, 1, 100, c -> c.core().batHeavyDamage());

  public static final List<Setting<?>> SETTINGS =
      List.of(
          BARE_HAND_DAMAGE,
          STRIKE_TICKS,
          STRIKE_HEAL_PERCENT,
          REGAIN_DELAY_SECONDS,
          REGAIN_HEALTH_TENTHS,
          REGAIN_HEALTH_PER_BLOOD,
          NIGHT_SPEED,
          NIGHT_JUMP,
          LEVITATION_DRAIN_SECONDS,
          BAT_DRAIN_SECONDS,
          BAT_SPRINT_DRAIN_SECONDS,
          BAT_HEAVY_DAMAGE);

  public CoreSettings {
    bareHandDamage = BARE_HAND_DAMAGE.clamp(bareHandDamage);
    strikeTicks = STRIKE_TICKS.clamp(strikeTicks);
    strikeHealPercent = STRIKE_HEAL_PERCENT.clamp(strikeHealPercent);
    regainDelaySeconds = REGAIN_DELAY_SECONDS.clamp(regainDelaySeconds);
    regainHealthTenths = REGAIN_HEALTH_TENTHS.clamp(regainHealthTenths);
    regainHealthPerBlood = REGAIN_HEALTH_PER_BLOOD.clamp(regainHealthPerBlood);
    nightSpeed = NIGHT_SPEED.clamp(nightSpeed);
    nightJump = NIGHT_JUMP.clamp(nightJump);
    levitationDrainSeconds = LEVITATION_DRAIN_SECONDS.clamp(levitationDrainSeconds);
    batDrainSeconds = BAT_DRAIN_SECONDS.clamp(batDrainSeconds);
    batSprintDrainSeconds = BAT_SPRINT_DRAIN_SECONDS.clamp(batSprintDrainSeconds);
    batHeavyDamage = BAT_HEAVY_DAMAGE.clamp(batHeavyDamage);
  }

  static CoreSettings from(final SettingValues values) {
    return new CoreSettings(
        values.get(BARE_HAND_DAMAGE),
        values.get(STRIKE_TICKS),
        values.get(STRIKE_HEAL_PERCENT),
        values.get(REGAIN_DELAY_SECONDS),
        values.get(REGAIN_HEALTH_TENTHS),
        values.get(REGAIN_HEALTH_PER_BLOOD),
        values.get(NIGHT_SPEED),
        values.get(NIGHT_JUMP),
        values.get(LEVITATION_DRAIN_SECONDS),
        values.get(BAT_DRAIN_SECONDS),
        values.get(BAT_SPRINT_DRAIN_SECONDS),
        values.get(BAT_HEAVY_DAMAGE));
  }
}
