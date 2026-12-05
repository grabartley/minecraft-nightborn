package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.config.GunSettings;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

public final class Unsteadiness {

  private record Seen(Vec3d at, long tick, long shakenAt) {}

  private static final Map<LivingEntity, Seen> SEEN = new WeakHashMap<>();

  private Unsteadiness() {}

  public static void watch(final LivingEntity holder, final GunSettings settings) {
    final long now = holder.getWorld().getTime();
    final Seen before = SEEN.get(holder);
    if (before != null && before.tick() == now) {
      return;
    }
    final Vec3d at = holder.getPos();
    final double moved = before == null ? 0.0 : at.subtract(before.at()).horizontalLength();
    final boolean shaken =
        Steadiness.shaken(
            moved,
            holder.isOnGround(),
            holder.age - holder.getLastAttackedTime(),
            settings.pistolShakenTicks());
    SEEN.put(
        holder,
        new Seen(at, now, shaken || before == null ? now : before.shakenAt()));
  }

  public static double share(final LivingEntity holder, final GunSettings settings) {
    watch(holder, settings);
    final Seen seen = SEEN.get(holder);
    return Steadiness.shakenShare(seen.tick() - seen.shakenAt(), settings.pistolSettleTicks());
  }
}
