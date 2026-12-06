package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.config.GunSettings;
import com.grahambartley.nightborn.config.NightbornConfig;
import com.grahambartley.nightborn.raid.NoiseAct;
import com.grahambartley.nightborn.sound.NightbornSounds;

public class PistolItem extends GeoGunItem {

  public static final int DURABILITY = 200;
  static final String CLIPS = "pistol";

  static final GunSounds SOUNDS =
      new GunSounds(
          NightbornSounds.PISTOL_SHOT,
          NightbornSounds.PISTOL_PRIME,
          NightbornSounds.PISTOL_PRIME_FOULED,
          NightbornSounds.PISTOL_SEAT,
          NightbornSounds.PISTOL_SEAT_FOULED,
          NightbornSounds.PISTOL_RAM,
          NightbornSounds.PISTOL_RAM_FOULED,
          NightbornSounds.GUN_POWDER,
          NightbornSounds.HAND_CROSSBOW_INTERRUPT);

  static final GunReport REPORT = new GunReport(NoiseAct.SHOT, 8, 6, 0.05);

  public PistolItem(final Settings settings) {
    super(settings);
  }

  @Override
  public GunProfile profile(final NightbornConfig config) {
    final GunSettings settings = config.guns();
    return new GunProfile(
        settings.pistolDamage(),
        settings.pistolTrueBlocks(),
        settings.pistolSpentBlocks(),
        settings.pistolStaggerTicks(),
        settings.pistolReloadTicks(),
        settings.pistolShotsPerPowder(),
        settings.pistolSteadySpread(),
        settings.pistolShakenSpread(),
        settings.pistolSettleTicks(),
        settings.pistolShakenTicks(),
        new Fouling(settings.gunCleanShots(), settings.gunFouledShots(), settings.gunChokedShots()),
        GunTags.PISTOL_ROUNDS,
        CLIPS,
        SOUNDS,
        REPORT);
  }
}
