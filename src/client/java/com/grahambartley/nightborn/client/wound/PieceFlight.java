package com.grahambartley.nightborn.client.wound;

import java.util.OptionalDouble;
import net.minecraft.util.math.Vec3d;

public record PieceFlight(
    Vec3d pos,
    Vec3d velocity,
    float pitch,
    float roll,
    float pitchSpin,
    float rollSpin,
    boolean landed) {

  static final double GRAVITY = 0.04;
  static final double DRAG = 0.98;
  static final float LYING = 90.0F;

  public static PieceFlight thrown(
      final Vec3d pos, final Vec3d velocity, final float pitchSpin, final float rollSpin) {
    return new PieceFlight(pos, velocity, 0.0F, 0.0F, pitchSpin, rollSpin, false);
  }

  public PieceFlight step(
      final OptionalDouble floor, final boolean blockedX, final boolean blockedZ) {
    if (landed) {
      return this;
    }
    final Vec3d moved =
        new Vec3d(
            blockedX ? 0.0 : velocity.x * DRAG,
            (velocity.y - GRAVITY) * DRAG,
            blockedZ ? 0.0 : velocity.z * DRAG);
    final Vec3d next = pos.add(moved);
    if (floor.isPresent() && moved.y <= 0.0 && next.y <= floor.getAsDouble()) {
      return new PieceFlight(
          new Vec3d(next.x, floor.getAsDouble(), next.z),
          Vec3d.ZERO,
          pitch + pitchSpin >= 0.0F ? LYING : -LYING,
          0.0F,
          0.0F,
          0.0F,
          true);
    }
    return new PieceFlight(
        next, moved, pitch + pitchSpin, roll + rollSpin, pitchSpin, rollSpin, false);
  }
}
