package com.grahambartley.nightborn.gore;

import com.grahambartley.nightborn.fight.Blow;
import java.util.Optional;

public final class GoreRules {

  private GoreRules() {}

  public static Optional<Gore> onHit(final boolean bleeds, final boolean vampire, final Blow blow) {
    if (!bleeds) {
      return Optional.empty();
    }
    if (blow.stake()) {
      return Optional.of(Gore.STAKE);
    }
    if (blow.silver() && vampire) {
      return Optional.of(Gore.SILVER);
    }
    if (blow.shot()) {
      return Optional.of(Gore.SHOT);
    }
    return blow.bite() ? Optional.of(Gore.BITE) : Optional.empty();
  }

  public static Optional<Gore> onDeath(
      final boolean bleeds, final boolean vampire, final Blow blow) {
    if (!bleeds) {
      return Optional.empty();
    }
    if (vampire && blow.stake()) {
      return Optional.of(Gore.STAKED);
    }
    if (blow.bite() && !vampire) {
      return Optional.of(Gore.DRAINED);
    }
    return onHit(true, vampire, blow);
  }

  public static Gore scattered(final Gore gore, final boolean pellets) {
    return gore == Gore.SHOT && pellets ? Gore.SCATTER : gore;
  }

  public static float entryShare(final double hitY, final double feetY, final double height) {
    return height <= 0.0 ? Float.NaN : (float) Math.clamp((hitY - feetY) / height, 0.0, 1.0);
  }

  public static float sprayYaw(final double dx, final double dz) {
    if (dx == 0.0 && dz == 0.0) {
      return Float.NaN;
    }
    return (float) Math.toDegrees(Math.atan2(dz, dx));
  }
}
