package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.config.GunSettings;
import com.grahambartley.nightborn.enchant.EnchantedValues;
import com.grahambartley.nightborn.gear.ShotEvents;
import com.grahambartley.nightborn.raid.HouseNoise;
import com.grahambartley.nightborn.raid.NoiseAct;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.sound.NightbornSounds;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

public final class Gunfire {

  public enum Outcome {
    NOT_LOADED,
    MISFIRE,
    FIRED
  }

  static final int SMOKE_PUFFS = 8;
  static final int FLASH_SPARKS = 6;

  private Gunfire() {}

  public static Outcome fire(
      final ServerWorld world,
      final LivingEntity shooter,
      final Hand hand,
      final ItemStack gun,
      final float aimSpread,
      @Nullable final LivingEntity target) {
    final GunState state = GunComponents.state(gun);
    if (!state.loaded()) {
      return Outcome.NOT_LOADED;
    }
    final GunSettings settings = ServerConfigService.current().guns();
    final GunProfile profile = GunItem.profile(gun).orElseThrow();
    final double misfire =
        fouling(gun, settings)
            .misfireChance(
                state.fouling() + 1,
                settings.gunMisfireStart(),
                settings.gunMisfireStep(),
                settings.gunsMisfire());
    final Vec3d muzzle = muzzle(shooter, hand);
    if (shooter.getRandom().nextDouble() < misfire) {
      GunComponents.set(gun, state.misfired());
      world.spawnParticles(
          ParticleTypes.SMOKE, muzzle.x, muzzle.y, muzzle.z, 2, 0.05, 0.05, 0.05, 0.01);
      world.playSound(
          null,
          shooter.getX(),
          shooter.getY(),
          shooter.getZ(),
          NightbornSounds.GUN_MISFIRE,
          SoundCategory.PLAYERS,
          1.0F,
          NightbornSounds.variedPitch(shooter.getRandom()));
      GunCues.shown(shooter, hand, GunCues.MISFIRE);
      return Outcome.MISFIRE;
    }
    final BallEntity ball = new BallEntity(world, shooter, state.round(), gun);
    final float spread = Math.max(aimSpread, spread(shooter, gun, profile));
    if (target == null) {
      ball.setVelocity(
          shooter, shooter.getPitch(), shooter.getYaw(), 0.0F, BallFlight.SPEED, spread);
    } else {
      ball.setVelocity(
          target.getX() - ball.getX(),
          target.getBodyY(0.5) - ball.getY(),
          target.getZ() - ball.getZ(),
          BallFlight.SPEED,
          spread);
    }
    world.spawnEntity(ball);
    GunComponents.set(gun, state.fired());
    gun.damage(1, shooter, LivingEntity.getSlotForHand(hand));
    report(world, shooter, muzzle, profile);
    HouseNoise.make(shooter, NoiseAct.SHOT);
    GunCues.shown(shooter, hand, GunCues.SHOT);
    ShotEvents.SHOT.invoker().shot(shooter, ball, gun.getItem());
    return Outcome.FIRED;
  }

  public static Fouling fouling(final ItemStack gun, final GunSettings settings) {
    return Fouling.of(
        settings.gunCleanShots(),
        settings.gunFouledShots(),
        settings.gunChokedShots(),
        Math.round(EnchantedValues.apply(gun, EnchantedValues.CLEAN_BORE, 0.0F)));
  }

  static float spread(final LivingEntity shooter, final ItemStack gun, final GunProfile profile) {
    return Steadiness.spread(
        profile.steadySpread(),
        profile.shakenSpread(),
        Unsteadiness.share(shooter, profile),
        Math.round(EnchantedValues.apply(gun, EnchantedValues.STEADY_HAND, 0.0F)));
  }

  private static Vec3d muzzle(final LivingEntity shooter, final Hand hand) {
    return shooter
        .getEyePos()
        .add(
            Muzzle.offset(
                shooter.getRotationVector(),
                shooter.getYaw(),
                GunCues.rightArm(shooter.getMainArm(), hand)));
  }

  private static void report(
      final ServerWorld world,
      final LivingEntity shooter,
      final Vec3d muzzle,
      final GunProfile profile) {
    world.playSound(
        null,
        muzzle.x,
        muzzle.y,
        muzzle.z,
        profile.sounds().shot(),
        SoundCategory.PLAYERS,
        1.0F,
        NightbornSounds.variedPitch(shooter.getRandom()));
    world.spawnParticles(ParticleTypes.FLASH, muzzle.x, muzzle.y, muzzle.z, 1, 0.0, 0.0, 0.0, 0.0);
    world.spawnParticles(
        ParticleTypes.LAVA, muzzle.x, muzzle.y, muzzle.z, FLASH_SPARKS, 0.05, 0.05, 0.05, 0.0);
    world.spawnParticles(
        ParticleTypes.LARGE_SMOKE,
        muzzle.x,
        muzzle.y,
        muzzle.z,
        SMOKE_PUFFS,
        0.15,
        0.1,
        0.15,
        0.01);
    world.spawnParticles(
        ParticleTypes.POOF, muzzle.x, muzzle.y, muzzle.z, SMOKE_PUFFS, 0.1, 0.1, 0.1, 0.02);
    MuzzleFlashBlock.flash(world, BlockPos.ofFloored(muzzle));
  }
}
