package com.grahambartley.nightborn.moment;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class MomentStance {

  static final int BEARINGS = 8;
  static final float FULL_TURN = 360.0F;
  static final float HALF_TURN = 180.0F;
  static final double TOO_CLOSE = 1.0E-4;
  static final double FLOOR_DEPTH = 0.25;

  public record Place(Vec3d spot, float subjectYaw, float officiantYaw) {}

  private MomentStance() {}

  public static float yawToward(final Vec3d from, final Vec3d to, final float fallback) {
    final double dx = to.x - from.x;
    final double dz = to.z - from.z;
    if (dx * dx + dz * dz < TOO_CLOSE) {
      return fallback;
    }
    return MathHelper.wrapDegrees(
        (float) (MathHelper.atan2(dz, dx) * MathHelper.DEGREES_PER_RADIAN) - 90.0F);
  }

  public static Place at(final Vec3d subject, final float subjectYaw, final double distance) {
    final float radians = subjectYaw * MathHelper.RADIANS_PER_DEGREE;
    return new Place(
        subject.add(-MathHelper.sin(radians) * distance, 0.0, MathHelper.cos(radians) * distance),
        MathHelper.wrapDegrees(subjectYaw),
        MathHelper.wrapDegrees(subjectYaw + HALF_TURN));
  }

  public static List<Place> around(
      final Vec3d subject, final Vec3d officiant, final float fallbackYaw, final double distance) {
    final float first = yawToward(subject, officiant, fallbackYaw);
    return IntStream.range(0, BEARINGS)
        .mapToObj(step -> at(subject, first + turn(step), distance))
        .toList();
  }

  public static Optional<Place> find(
      final Vec3d subject,
      final Vec3d officiant,
      final float fallbackYaw,
      final double distance,
      final Predicate<Place> fits) {
    return around(subject, officiant, fallbackYaw, distance).stream().filter(fits).findFirst();
  }

  public static Box floor(final Box body) {
    return new Box(body.minX, body.minY - FLOOR_DEPTH, body.minZ, body.maxX, body.minY, body.maxZ);
  }

  static float turn(final int step) {
    final float size = FULL_TURN / BEARINGS;
    final int rank = (step + 1) / 2;
    return step % 2 == 0 ? -rank * size : rank * size;
  }
}
