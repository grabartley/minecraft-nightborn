package com.grahambartley.nightborn.config;

import java.util.List;

public record GunSettings(
    int pistolStaggerTicks, int musketoonGroundTicks, int musketoonClearBlocks) {

  static final String SECTION = GearSettings.SECTION;

  public static final IntSetting PISTOL_STAGGER_TICKS =
      new IntSetting(SECTION, "pistolStaggerTicks", 40, 0, 200, c -> c.guns().pistolStaggerTicks());
  public static final IntSetting MUSKETOON_GROUND_TICKS =
      new IntSetting(
          SECTION, "musketoonGroundTicks", 10, 1, 200, c -> c.guns().musketoonGroundTicks());
  public static final IntSetting MUSKETOON_CLEAR_BLOCKS =
      new IntSetting(
          SECTION, "musketoonClearBlocks", 8, 0, 32, c -> c.guns().musketoonClearBlocks());

  public static final List<Setting<?>> SETTINGS =
      List.of(PISTOL_STAGGER_TICKS, MUSKETOON_GROUND_TICKS, MUSKETOON_CLEAR_BLOCKS);

  public GunSettings {
    pistolStaggerTicks = PISTOL_STAGGER_TICKS.clamp(pistolStaggerTicks);
    musketoonGroundTicks = MUSKETOON_GROUND_TICKS.clamp(musketoonGroundTicks);
    musketoonClearBlocks = MUSKETOON_CLEAR_BLOCKS.clamp(musketoonClearBlocks);
  }

  static GunSettings from(final SettingValues values) {
    return new GunSettings(
        values.get(PISTOL_STAGGER_TICKS),
        values.get(MUSKETOON_GROUND_TICKS),
        values.get(MUSKETOON_CLEAR_BLOCKS));
  }
}
