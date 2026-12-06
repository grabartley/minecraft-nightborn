package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.config.MusketoonSettings;
import com.grahambartley.nightborn.config.NightbornConfig;
import com.grahambartley.nightborn.enchant.EnchantedValues;
import com.grahambartley.nightborn.raid.NoiseAct;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.sound.NightbornSounds;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

public class MusketoonItem extends GeoGunItem {

  public static final int DURABILITY = 160;
  static final String CLIPS = "pistol";

  static final GunSounds SOUNDS =
      new GunSounds(
          NightbornSounds.MUSKETOON_SHOT,
          NightbornSounds.MUSKETOON_PRIME,
          NightbornSounds.MUSKETOON_PRIME_FOULED,
          NightbornSounds.MUSKETOON_SEAT,
          NightbornSounds.MUSKETOON_SEAT_FOULED,
          NightbornSounds.MUSKETOON_RAM,
          NightbornSounds.MUSKETOON_RAM_FOULED,
          NightbornSounds.GUN_POWDER,
          NightbornSounds.HAND_CROSSBOW_INTERRUPT);

  static final GunReport REPORT = new GunReport(NoiseAct.MUSKETOON_SHOT, 20, 14, 0.12);

  public MusketoonItem(final Settings settings) {
    super(settings);
  }

  @Override
  public GunProfile profile(final NightbornConfig config) {
    final MusketoonSettings settings = config.musketoon();
    return new GunProfile(
        settings.pelletDamage(),
        settings.trueBlocks(),
        settings.spentBlocks(),
        0,
        settings.reloadTicks(),
        settings.shotsPerPowder(),
        0,
        0,
        0,
        0,
        new Fouling(settings.cleanShots(), settings.fouledShots(), settings.chokedShots()),
        GunTags.MUSKETOON_ROUNDS,
        CLIPS,
        SOUNDS,
        REPORT);
  }

  public static boolean crowded(final ItemStack otherHand) {
    return !otherHand.isEmpty();
  }

  @Override
  protected ProjectileEntity discharge(
      final ServerWorld world,
      final LivingEntity shooter,
      final Hand hand,
      final ItemStack gun,
      final GunState state,
      final float aimSpread,
      @Nullable final LivingEntity target) {
    final MusketoonSettings settings = ServerConfigService.current().musketoon();
    final boolean crowded =
        crowded(shooter.getStackInHand(hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND));
    final double halfAngle =
        Math.max(
            aimSpread,
            PelletCone.halfAngle(
                settings.cone(crowded),
                Math.round(EnchantedValues.apply(gun, EnchantedValues.STEADY_HAND, 0.0F))));
    final Vec3d aim =
        target == null
            ? shooter.getRotationVector()
            : target.getBoundingBox().getCenter().subtract(shooter.getEyePos());
    final ShotEntity shot =
        Volley.fire(world, shooter, gun, state.round(), aim, halfAngle, settings);
    Volley.kick(shooter, aim, settings.kickBlocks(crowded));
    return shot;
  }
}
