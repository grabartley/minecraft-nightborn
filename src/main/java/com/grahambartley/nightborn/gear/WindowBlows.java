package com.grahambartley.nightborn.gear;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.vampire.Vampires;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.util.Identifier;

public final class WindowBlows {

  record Landed(long tick, DamageSource blow) {}

  static final AttachmentType<Landed> LANDED =
      AttachmentRegistry.create(Identifier.of(Nightborn.MOD_ID, "window_blow"));

  private WindowBlows() {}

  public static boolean landedBy(final LivingEntity victim, final DamageSource source) {
    return earned(victim.getAttached(LANDED), victim.getWorld().getTime(), source);
  }

  static boolean earned(final Landed landed, final long now, final DamageSource blow) {
    return landed != null && landed.tick() == now && landed.blow() == blow;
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
      target.setAttached(LANDED, new Landed(target.getWorld().getTime(), source));
    }
    return weapon.windowBlow(amount);
  }
}
