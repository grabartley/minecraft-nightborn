package com.grahambartley.nightborn.gun;

import com.grahambartley.shared.guns.api.GunContents;
import com.grahambartley.shared.guns.api.GunInfo;
import com.grahambartley.shared.guns.api.GunShooting;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import java.util.List;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public final class Guns {

  private Guns() {}

  public static boolean scatters(final World world, final ItemStack gun) {
    return GunInfo.of(world, gun).map(GunInfo::stats).filter(Guns::scatters).isPresent();
  }

  static boolean scatters(final GunStats stats) {
    return stats.integer(GunStat.PELLETS) > 1;
  }

  public static boolean scattered(final World world, final DamageSource source) {
    return shot(source) && scatters(world, source.getWeaponStack());
  }

  public static boolean singleBall(final World world, final DamageSource source) {
    return shot(source) && !scatters(world, source.getWeaponStack());
  }

  public static boolean shot(final DamageSource source) {
    return source.getSource() != null && GunShooting.round(source.getSource()).isPresent();
  }

  public static float spread(final World world, final ItemStack gun, final float spread) {
    return scatters(world, gun) ? 0.0F : spread;
  }

  public static void load(final World world, final ItemStack gun, final ItemStack round) {
    GunInfo.of(world, gun).ifPresent(info -> loaded(info.stats(), round).putIn(gun));
  }

  private static GunContents loaded(final GunStats stats, final ItemStack round) {
    final int charge = stats.integer(GunStat.CHARGE_SHOTS);
    return new GunContents(
        round, List.of(), round.isEmpty() ? charge : charge - 1, 0, 0, false, false);
  }
}
