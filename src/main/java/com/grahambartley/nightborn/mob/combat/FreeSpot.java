package com.grahambartley.nightborn.mob.combat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.math.Vec3d;

public final class FreeSpot {

  public static final int RING = 8;

  private FreeSpot() {}

  public static boolean crowded(final Vec3d self, final List<Vec3d> mates, final double gap) {
    return gap > 0.0 && mates.stream().anyMatch(mate -> flat(self, mate) < gap);
  }

  public static List<Vec3d> ring(final Vec3d around, final double radius) {
    final List<Vec3d> spots = new ArrayList<>(RING);
    for (int each = 0; each < RING; each++) {
      final double angle = 2.0 * Math.PI * each / RING;
      spots.add(around.add(Math.cos(angle) * radius, 0.0, Math.sin(angle) * radius));
    }
    return spots;
  }

  public static Optional<Vec3d> pick(
      final Vec3d self, final List<Vec3d> open, final List<Vec3d> mates, final double gap) {
    return open.stream()
        .filter(spot -> !crowded(spot, mates, gap))
        .min(Comparator.comparingDouble(spot -> flat(self, spot)));
  }

  public static double flat(final Vec3d one, final Vec3d other) {
    final double dx = one.x - other.x;
    final double dz = one.z - other.z;
    return Math.sqrt(dx * dx + dz * dz);
  }
}
