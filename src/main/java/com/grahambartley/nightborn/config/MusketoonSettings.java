package com.grahambartley.nightborn.config;

import java.util.List;

public record MusketoonSettings(
    int pellets,
    int pelletDamage,
    int trueBlocks,
    int quarterBlocks,
    int spentBlocks,
    int cone,
    int crowdedCone,
    int knockdownPellets,
    int knockbackHundredths,
    int kickHundredths,
    int crowdedKickHundredths,
    int groundTicks,
    int clearBlocks,
    int shotsPerPowder,
    int reloadTicks,
    int cleanShots,
    int fouledShots,
    int chokedShots) {

  static final String SECTION = GearSettings.SECTION;

  public static final IntSetting PELLETS =
      new IntSetting(SECTION, "musketoonPellets", 10, 1, 32, c -> c.musketoon().pellets());
  public static final IntSetting PELLET_DAMAGE =
      new IntSetting(SECTION, "musketoonPelletDamage", 2, 1, 20, c -> c.musketoon().pelletDamage());
  public static final IntSetting TRUE_BLOCKS =
      new IntSetting(SECTION, "musketoonTrueBlocks", 5, 1, 32, c -> c.musketoon().trueBlocks());
  public static final IntSetting QUARTER_BLOCKS =
      new IntSetting(
          SECTION, "musketoonQuarterBlocks", 8, 2, 48, c -> c.musketoon().quarterBlocks());
  public static final IntSetting SPENT_BLOCKS =
      new IntSetting(SECTION, "musketoonSpentBlocks", 15, 3, 64, c -> c.musketoon().spentBlocks());
  public static final IntSetting CONE =
      new IntSetting(SECTION, "musketoonCone", 6, 0, 45, c -> c.musketoon().cone());
  public static final IntSetting CROWDED_CONE =
      new IntSetting(SECTION, "musketoonCrowdedCone", 14, 0, 60, c -> c.musketoon().crowdedCone());
  public static final IntSetting KNOCKDOWN_PELLETS =
      new IntSetting(
          SECTION, "musketoonKnockdownPellets", 4, 1, 32, c -> c.musketoon().knockdownPellets());
  public static final IntSetting KNOCKBACK_HUNDREDTHS =
      new IntSetting(
          SECTION,
          "musketoonKnockbackHundredths",
          150,
          0,
          800,
          c -> c.musketoon().knockbackHundredths());
  public static final IntSetting KICK_HUNDREDTHS =
      new IntSetting(
          SECTION, "musketoonKickHundredths", 30, 0, 400, c -> c.musketoon().kickHundredths());
  public static final IntSetting CROWDED_KICK_HUNDREDTHS =
      new IntSetting(
          SECTION,
          "musketoonCrowdedKickHundredths",
          60,
          0,
          400,
          c -> c.musketoon().crowdedKickHundredths());
  public static final IntSetting GROUND_TICKS =
      new IntSetting(SECTION, "musketoonGroundTicks", 10, 1, 200, c -> c.musketoon().groundTicks());
  public static final IntSetting CLEAR_BLOCKS =
      new IntSetting(SECTION, "musketoonClearBlocks", 8, 0, 32, c -> c.musketoon().clearBlocks());
  public static final IntSetting SHOTS_PER_POWDER =
      new IntSetting(
          SECTION, "musketoonShotsPerPowder", 10, 1, 64, c -> c.musketoon().shotsPerPowder());
  public static final IntSetting RELOAD_TICKS =
      new IntSetting(
          SECTION, "musketoonReloadTicks", 240, 30, 1200, c -> c.musketoon().reloadTicks());
  public static final IntSetting CLEAN_SHOTS =
      new IntSetting(SECTION, "musketoonCleanShots", 6, 1, 200, c -> c.musketoon().cleanShots());
  public static final IntSetting FOULED_SHOTS =
      new IntSetting(SECTION, "musketoonFouledShots", 4, 1, 200, c -> c.musketoon().fouledShots());
  public static final IntSetting CHOKED_SHOTS =
      new IntSetting(SECTION, "musketoonChokedShots", 6, 1, 200, c -> c.musketoon().chokedShots());

  public static final List<Setting<?>> SETTINGS =
      List.of(
          PELLETS,
          PELLET_DAMAGE,
          TRUE_BLOCKS,
          QUARTER_BLOCKS,
          SPENT_BLOCKS,
          CONE,
          CROWDED_CONE,
          KNOCKDOWN_PELLETS,
          KNOCKBACK_HUNDREDTHS,
          KICK_HUNDREDTHS,
          CROWDED_KICK_HUNDREDTHS,
          GROUND_TICKS,
          CLEAR_BLOCKS,
          SHOTS_PER_POWDER,
          RELOAD_TICKS,
          CLEAN_SHOTS,
          FOULED_SHOTS,
          CHOKED_SHOTS);

  public MusketoonSettings {
    pellets = PELLETS.clamp(pellets);
    pelletDamage = PELLET_DAMAGE.clamp(pelletDamage);
    trueBlocks = TRUE_BLOCKS.clamp(trueBlocks);
    quarterBlocks = Math.max(trueBlocks + 1, QUARTER_BLOCKS.clamp(quarterBlocks));
    spentBlocks = Math.max(quarterBlocks + 1, SPENT_BLOCKS.clamp(spentBlocks));
    cone = CONE.clamp(cone);
    crowdedCone = Math.max(cone, CROWDED_CONE.clamp(crowdedCone));
    knockdownPellets = KNOCKDOWN_PELLETS.clamp(knockdownPellets);
    knockbackHundredths = KNOCKBACK_HUNDREDTHS.clamp(knockbackHundredths);
    kickHundredths = KICK_HUNDREDTHS.clamp(kickHundredths);
    crowdedKickHundredths =
        Math.max(kickHundredths, CROWDED_KICK_HUNDREDTHS.clamp(crowdedKickHundredths));
    groundTicks = GROUND_TICKS.clamp(groundTicks);
    clearBlocks = CLEAR_BLOCKS.clamp(clearBlocks);
    shotsPerPowder = SHOTS_PER_POWDER.clamp(shotsPerPowder);
    reloadTicks = RELOAD_TICKS.clamp(reloadTicks);
    cleanShots = CLEAN_SHOTS.clamp(cleanShots);
    fouledShots = FOULED_SHOTS.clamp(fouledShots);
    chokedShots = CHOKED_SHOTS.clamp(chokedShots);
  }

  public int cone(final boolean crowded) {
    return crowded ? crowdedCone : cone;
  }

  public double kickBlocks(final boolean crowded) {
    return (crowded ? crowdedKickHundredths : kickHundredths) / 100.0;
  }

  public double knockbackBlocks() {
    return knockbackHundredths / 100.0;
  }

  static MusketoonSettings from(final SettingValues values) {
    return new MusketoonSettings(
        values.get(PELLETS),
        values.get(PELLET_DAMAGE),
        values.get(TRUE_BLOCKS),
        values.get(QUARTER_BLOCKS),
        values.get(SPENT_BLOCKS),
        values.get(CONE),
        values.get(CROWDED_CONE),
        values.get(KNOCKDOWN_PELLETS),
        values.get(KNOCKBACK_HUNDREDTHS),
        values.get(KICK_HUNDREDTHS),
        values.get(CROWDED_KICK_HUNDREDTHS),
        values.get(GROUND_TICKS),
        values.get(CLEAR_BLOCKS),
        values.get(SHOTS_PER_POWDER),
        values.get(RELOAD_TICKS),
        values.get(CLEAN_SHOTS),
        values.get(FOULED_SHOTS),
        values.get(CHOKED_SHOTS));
  }
}
