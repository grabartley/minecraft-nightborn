package com.grahambartley.nightborn.servant.job;

import java.util.Locale;
import net.minecraft.util.math.BlockPos;

public enum Bearing {
  SOUTH,
  SOUTH_WEST,
  WEST,
  NORTH_WEST,
  NORTH,
  NORTH_EAST,
  EAST,
  SOUTH_EAST;

  public static Bearing of(final double dx, final double dz) {
    final double degrees = Math.toDegrees(Math.atan2(-dx, dz));
    final int sector = (int) Math.floorMod(Math.round(degrees / 45.0), values().length);
    return values()[sector];
  }

  public static Bearing between(final BlockPos from, final BlockPos to) {
    return of(to.getX() - from.getX(), to.getZ() - from.getZ());
  }

  public static int blocks(final BlockPos from, final BlockPos to) {
    final double dx = to.getX() - from.getX();
    final double dz = to.getZ() - from.getZ();
    return (int) Math.round(Math.sqrt(dx * dx + dz * dz));
  }

  public String translationKey() {
    return "nightborn.bearing." + name().toLowerCase(Locale.ROOT);
  }
}
