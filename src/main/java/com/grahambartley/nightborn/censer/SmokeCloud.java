package com.grahambartley.nightborn.censer;

import java.util.Comparator;
import java.util.List;

public final class SmokeCloud {

  private SmokeCloud() {}

  public static boolean inside(
      final double dx,
      final double dz,
      final double feetY,
      final double headY,
      final double cloudY,
      final double radius) {
    return dx * dx + dz * dz <= radius * radius
        && headY >= cloudY
        && feetY <= cloudY + radius * 2.0;
  }

  public static boolean active(final int age, final int formTicks, final int smokeTicks) {
    return age >= formTicks && age < formTicks + smokeTicks;
  }

  public static boolean spent(final int age, final int formTicks, final int smokeTicks) {
    return age >= formTicks + smokeTicks;
  }

  public static <T> List<T> overLimit(
      final List<T> clouds, final Comparator<T> oldestFirst, final int limit) {
    if (clouds.size() <= limit) {
      return List.of();
    }
    return clouds.stream().sorted(oldestFirst).limit(clouds.size() - (long) limit).toList();
  }

  public static float fade(final int age, final int formTicks, final int smokeTicks) {
    if (age < formTicks) {
      return 0.0F;
    }
    final int into = age - formTicks;
    final int edge = Math.max(1, smokeTicks / 4);
    final float in = Math.min(1.0F, (into + 1) / (float) edge);
    final float out = Math.min(1.0F, (smokeTicks - into) / (float) edge);
    return Math.clamp(Math.min(in, out), 0.0F, 1.0F);
  }
}
