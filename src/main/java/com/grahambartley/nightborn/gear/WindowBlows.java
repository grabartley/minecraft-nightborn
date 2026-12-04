package com.grahambartley.nightborn.gear;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.gore.GoreParticles;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.sound.NightbornSounds;
import com.grahambartley.nightborn.vampire.Vampires;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

public final class WindowBlows {

  static final int BURST = 12;
  static final double SPREAD = 0.25;
  static final double BURST_SPEED = 0.15;

  static final AttachmentType<Long> LANDED =
      AttachmentRegistry.create(Identifier.of(Nightborn.MOD_ID, "window_blow"));

  private WindowBlows() {}

  public static boolean landedOn(final LivingEntity victim) {
    final Long tick = victim.getAttached(LANDED);
    return tick != null && tick == victim.getWorld().getTime();
  }

  public static boolean window(final boolean vampire, final boolean melee, final boolean held) {
    return vampire && melee && held;
  }

  public static boolean lands(final LivingEntity target, final DamageSource source) {
    return window(Vampires.isVampire(target), VampireBane.meleeBlow(source), Holds.still(target));
  }

  public static float scale(
      final LivingEntity target, final DamageSource source, final float amount) {
    if (!lands(target, source)) {
      return amount;
    }
    final HunterWeapon weapon =
        HunterWeapons.of(target.getRegistryManager(), source.getWeaponStack());
    if (weapon.windowMultiplier() > 1.0) {
      target.setAttached(LANDED, target.getWorld().getTime());
      show(target);
    }
    return weapon.windowBlow(amount, true);
  }

  private static void show(final LivingEntity target) {
    if (!(target.getWorld() instanceof ServerWorld world)) {
      return;
    }
    world.playSound(
        null,
        target.getBlockPos(),
        NightbornSounds.WINDOW_BLOW,
        target.getSoundCategory(),
        1.0F,
        NightbornSounds.variedPitch(target.getRandom()));
    world.spawnParticles(
        GoreParticles.SPLAT,
        target.getX(),
        target.getBodyY(0.6),
        target.getZ(),
        BURST,
        SPREAD,
        SPREAD,
        SPREAD,
        BURST_SPEED);
  }
}
