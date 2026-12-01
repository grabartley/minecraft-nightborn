package com.grahambartley.nightborn.config;

import java.util.List;

public record DismembermentSettings(
    boolean enabled,
    boolean playersMaimed,
    int severChance,
    int strongBlow,
    int massiveBlow,
    int badlyHurt,
    int humanBleedSeconds,
    int vampireBleedSeconds,
    int bleedPulseSeconds,
    int vampireRegrowMinutes,
    int drainRegrowPercent,
    int beheadedDownedPercent,
    int headlessHearing,
    int headlessVoiceRange) {

  static final String SECTION = "dismemberment";

  public static final BoolSetting ENABLED =
      new BoolSetting(SECTION, "enabled", true, c -> c.dismemberment().enabled());
  public static final BoolSetting PLAYERS_MAIMED =
      new BoolSetting(SECTION, "playersMaimed", true, c -> c.dismemberment().playersMaimed());
  public static final IntSetting SEVER_CHANCE =
      new IntSetting(SECTION, "severChance", 15, 0, 100, c -> c.dismemberment().severChance());
  public static final IntSetting STRONG_BLOW =
      new IntSetting(SECTION, "strongBlow", 15, 1, 100, c -> c.dismemberment().strongBlow());
  public static final IntSetting MASSIVE_BLOW =
      new IntSetting(SECTION, "massiveBlow", 50, 1, 100, c -> c.dismemberment().massiveBlow());
  public static final IntSetting BADLY_HURT =
      new IntSetting(SECTION, "badlyHurt", 35, 0, 100, c -> c.dismemberment().badlyHurt());

  public static final IntSetting HUMAN_BLEED_SECONDS =
      new IntSetting(
          SECTION, "humanBleedSeconds", 60, 0, 600, c -> c.dismemberment().humanBleedSeconds());
  public static final IntSetting VAMPIRE_BLEED_SECONDS =
      new IntSetting(
          SECTION, "vampireBleedSeconds", 20, 0, 600, c -> c.dismemberment().vampireBleedSeconds());
  public static final IntSetting BLEED_PULSE_SECONDS =
      new IntSetting(
          SECTION, "bleedPulseSeconds", 3, 1, 60, c -> c.dismemberment().bleedPulseSeconds());

  public static final IntSetting VAMPIRE_REGROW_MINUTES =
      new IntSetting(
          SECTION,
          "vampireRegrowMinutes",
          20,
          1,
          240,
          c -> c.dismemberment().vampireRegrowMinutes());
  public static final IntSetting DRAIN_REGROW_PERCENT =
      new IntSetting(
          SECTION, "drainRegrowPercent", 10, 0, 100, c -> c.dismemberment().drainRegrowPercent());

  public static final IntSetting BEHEADED_DOWNED_PERCENT =
      new IntSetting(
          SECTION,
          "beheadedDownedPercent",
          200,
          100,
          1000,
          c -> c.dismemberment().beheadedDownedPercent());
  public static final IntSetting HEADLESS_HEARING =
      new IntSetting(
          SECTION, "headlessHearing", 8, 1, 32, c -> c.dismemberment().headlessHearing());
  public static final IntSetting HEADLESS_VOICE_RANGE =
      new IntSetting(
          SECTION, "headlessVoiceRange", 32, 1, 128, c -> c.dismemberment().headlessVoiceRange());

  public static final List<Setting<?>> SETTINGS =
      List.of(
          ENABLED,
          PLAYERS_MAIMED,
          SEVER_CHANCE,
          STRONG_BLOW,
          MASSIVE_BLOW,
          BADLY_HURT,
          HUMAN_BLEED_SECONDS,
          VAMPIRE_BLEED_SECONDS,
          BLEED_PULSE_SECONDS,
          VAMPIRE_REGROW_MINUTES,
          DRAIN_REGROW_PERCENT,
          BEHEADED_DOWNED_PERCENT,
          HEADLESS_HEARING,
          HEADLESS_VOICE_RANGE);

  public DismembermentSettings {
    severChance = SEVER_CHANCE.clamp(severChance);
    strongBlow = STRONG_BLOW.clamp(strongBlow);
    massiveBlow = MASSIVE_BLOW.clamp(massiveBlow);
    badlyHurt = BADLY_HURT.clamp(badlyHurt);
    humanBleedSeconds = HUMAN_BLEED_SECONDS.clamp(humanBleedSeconds);
    vampireBleedSeconds = VAMPIRE_BLEED_SECONDS.clamp(vampireBleedSeconds);
    bleedPulseSeconds = BLEED_PULSE_SECONDS.clamp(bleedPulseSeconds);
    vampireRegrowMinutes = VAMPIRE_REGROW_MINUTES.clamp(vampireRegrowMinutes);
    drainRegrowPercent = DRAIN_REGROW_PERCENT.clamp(drainRegrowPercent);
    beheadedDownedPercent = BEHEADED_DOWNED_PERCENT.clamp(beheadedDownedPercent);
    headlessHearing = HEADLESS_HEARING.clamp(headlessHearing);
    headlessVoiceRange = HEADLESS_VOICE_RANGE.clamp(headlessVoiceRange);
  }

  static DismembermentSettings from(final SettingValues values) {
    return new DismembermentSettings(
        values.get(ENABLED),
        values.get(PLAYERS_MAIMED),
        values.get(SEVER_CHANCE),
        values.get(STRONG_BLOW),
        values.get(MASSIVE_BLOW),
        values.get(BADLY_HURT),
        values.get(HUMAN_BLEED_SECONDS),
        values.get(VAMPIRE_BLEED_SECONDS),
        values.get(BLEED_PULSE_SECONDS),
        values.get(VAMPIRE_REGROW_MINUTES),
        values.get(DRAIN_REGROW_PERCENT),
        values.get(BEHEADED_DOWNED_PERCENT),
        values.get(HEADLESS_HEARING),
        values.get(HEADLESS_VOICE_RANGE));
  }
}
