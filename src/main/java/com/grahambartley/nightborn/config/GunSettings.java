package com.grahambartley.nightborn.config;

import java.util.List;

public record GunSettings(
    int pistolDamage,
    int pistolTrueBlocks,
    int pistolSpentBlocks,
    int pistolReloadTicks,
    int pistolStaggerTicks,
    int pistolShotsPerPowder,
    int pistolSteadySpread,
    int pistolShakenSpread,
    int pistolSettleTicks,
    int pistolShakenTicks,
    int gunCleanShots,
    int gunFouledShots,
    int gunChokedShots,
    int gunFouledReloadPercent,
    int gunMisfireStart,
    int gunMisfireStep,
    boolean gunsMisfire,
    int gunCleaningTicks) {

  static final String SECTION = GearSettings.SECTION;

  public static final IntSetting PISTOL_DAMAGE =
      new IntSetting(SECTION, "pistolDamage", 9, 1, 40, c -> c.guns().pistolDamage());
  public static final IntSetting PISTOL_TRUE_BLOCKS =
      new IntSetting(SECTION, "pistolTrueBlocks", 16, 1, 64, c -> c.guns().pistolTrueBlocks());
  public static final IntSetting PISTOL_SPENT_BLOCKS =
      new IntSetting(SECTION, "pistolSpentBlocks", 32, 2, 128, c -> c.guns().pistolSpentBlocks());
  public static final IntSetting PISTOL_RELOAD_TICKS =
      new IntSetting(
          SECTION, "pistolReloadTicks", 160, 30, 1200, c -> c.guns().pistolReloadTicks());
  public static final IntSetting PISTOL_STAGGER_TICKS =
      new IntSetting(SECTION, "pistolStaggerTicks", 40, 0, 200, c -> c.guns().pistolStaggerTicks());
  public static final IntSetting PISTOL_SHOTS_PER_POWDER =
      new IntSetting(
          SECTION, "pistolShotsPerPowder", 20, 1, 64, c -> c.guns().pistolShotsPerPowder());
  public static final IntSetting PISTOL_STEADY_SPREAD =
      new IntSetting(SECTION, "pistolSteadySpread", 1, 0, 30, c -> c.guns().pistolSteadySpread());
  public static final IntSetting PISTOL_SHAKEN_SPREAD =
      new IntSetting(SECTION, "pistolShakenSpread", 6, 0, 45, c -> c.guns().pistolShakenSpread());
  public static final IntSetting PISTOL_SETTLE_TICKS =
      new IntSetting(SECTION, "pistolSettleTicks", 10, 0, 100, c -> c.guns().pistolSettleTicks());
  public static final IntSetting PISTOL_SHAKEN_TICKS =
      new IntSetting(SECTION, "pistolShakenTicks", 20, 0, 200, c -> c.guns().pistolShakenTicks());
  public static final IntSetting GUN_CLEAN_SHOTS =
      new IntSetting(SECTION, "gunCleanShots", 10, 1, 200, c -> c.guns().gunCleanShots());
  public static final IntSetting GUN_FOULED_SHOTS =
      new IntSetting(SECTION, "gunFouledShots", 8, 1, 200, c -> c.guns().gunFouledShots());
  public static final IntSetting GUN_CHOKED_SHOTS =
      new IntSetting(SECTION, "gunChokedShots", 6, 1, 200, c -> c.guns().gunChokedShots());
  public static final IntSetting GUN_FOULED_RELOAD_PERCENT =
      new IntSetting(
          SECTION, "gunFouledReloadPercent", 33, 0, 300, c -> c.guns().gunFouledReloadPercent());
  public static final IntSetting GUN_MISFIRE_START =
      new IntSetting(SECTION, "gunMisfireStart", 10, 0, 100, c -> c.guns().gunMisfireStart());
  public static final IntSetting GUN_MISFIRE_STEP =
      new IntSetting(SECTION, "gunMisfireStep", 10, 0, 100, c -> c.guns().gunMisfireStep());
  public static final BoolSetting GUNS_MISFIRE =
      new BoolSetting(SECTION, "gunsMisfire", true, c -> c.guns().gunsMisfire());
  public static final IntSetting GUN_CLEANING_TICKS =
      new IntSetting(SECTION, "gunCleaningTicks", 60, 1, 600, c -> c.guns().gunCleaningTicks());

  public static final List<Setting<?>> SETTINGS =
      List.of(
          PISTOL_DAMAGE,
          PISTOL_TRUE_BLOCKS,
          PISTOL_SPENT_BLOCKS,
          PISTOL_RELOAD_TICKS,
          PISTOL_STAGGER_TICKS,
          PISTOL_SHOTS_PER_POWDER,
          PISTOL_STEADY_SPREAD,
          PISTOL_SHAKEN_SPREAD,
          PISTOL_SETTLE_TICKS,
          PISTOL_SHAKEN_TICKS,
          GUN_CLEAN_SHOTS,
          GUN_FOULED_SHOTS,
          GUN_CHOKED_SHOTS,
          GUN_FOULED_RELOAD_PERCENT,
          GUN_MISFIRE_START,
          GUN_MISFIRE_STEP,
          GUNS_MISFIRE,
          GUN_CLEANING_TICKS);

  public GunSettings {
    pistolDamage = PISTOL_DAMAGE.clamp(pistolDamage);
    pistolTrueBlocks = PISTOL_TRUE_BLOCKS.clamp(pistolTrueBlocks);
    pistolSpentBlocks =
        Math.max(pistolTrueBlocks + 1, PISTOL_SPENT_BLOCKS.clamp(pistolSpentBlocks));
    pistolReloadTicks = PISTOL_RELOAD_TICKS.clamp(pistolReloadTicks);
    pistolStaggerTicks = PISTOL_STAGGER_TICKS.clamp(pistolStaggerTicks);
    pistolShotsPerPowder = PISTOL_SHOTS_PER_POWDER.clamp(pistolShotsPerPowder);
    pistolSteadySpread = PISTOL_STEADY_SPREAD.clamp(pistolSteadySpread);
    pistolShakenSpread =
        Math.max(pistolSteadySpread, PISTOL_SHAKEN_SPREAD.clamp(pistolShakenSpread));
    pistolSettleTicks = PISTOL_SETTLE_TICKS.clamp(pistolSettleTicks);
    pistolShakenTicks = PISTOL_SHAKEN_TICKS.clamp(pistolShakenTicks);
    gunCleanShots = GUN_CLEAN_SHOTS.clamp(gunCleanShots);
    gunFouledShots = GUN_FOULED_SHOTS.clamp(gunFouledShots);
    gunChokedShots = GUN_CHOKED_SHOTS.clamp(gunChokedShots);
    gunFouledReloadPercent = GUN_FOULED_RELOAD_PERCENT.clamp(gunFouledReloadPercent);
    gunMisfireStart = GUN_MISFIRE_START.clamp(gunMisfireStart);
    gunMisfireStep = GUN_MISFIRE_STEP.clamp(gunMisfireStep);
    gunCleaningTicks = GUN_CLEANING_TICKS.clamp(gunCleaningTicks);
  }

  static GunSettings from(final SettingValues values) {
    return new GunSettings(
        values.get(PISTOL_DAMAGE),
        values.get(PISTOL_TRUE_BLOCKS),
        values.get(PISTOL_SPENT_BLOCKS),
        values.get(PISTOL_RELOAD_TICKS),
        values.get(PISTOL_STAGGER_TICKS),
        values.get(PISTOL_SHOTS_PER_POWDER),
        values.get(PISTOL_STEADY_SPREAD),
        values.get(PISTOL_SHAKEN_SPREAD),
        values.get(PISTOL_SETTLE_TICKS),
        values.get(PISTOL_SHAKEN_TICKS),
        values.get(GUN_CLEAN_SHOTS),
        values.get(GUN_FOULED_SHOTS),
        values.get(GUN_CHOKED_SHOTS),
        values.get(GUN_FOULED_RELOAD_PERCENT),
        values.get(GUN_MISFIRE_START),
        values.get(GUN_MISFIRE_STEP),
        values.get(GUNS_MISFIRE),
        values.get(GUN_CLEANING_TICKS));
  }
}
