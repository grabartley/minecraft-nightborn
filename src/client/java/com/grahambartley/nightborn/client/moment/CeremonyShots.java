package com.grahambartley.nightborn.client.moment;

import com.grahambartley.nightborn.moment.MomentShot;
import java.util.List;
import net.minecraft.util.math.MathHelper;

public final class CeremonyShots {

  static final float HALF_TURN = 180.0F;

  private CeremonyShots() {}

  public static CeremonyCamera.Shot at(
      final List<MomentShot> shots, final float facingYaw, final float progress) {
    final MomentShot shot = blend(shots, MathHelper.clamp(progress, 0.0F, 1.0F));
    return new CeremonyCamera.Shot(
        facingYaw + HALF_TURN + shot.bearing(),
        shot.pitch(),
        shot.distance(),
        shot.lift(),
        shot.ahead(),
        facingYaw);
  }

  static MomentShot blend(final List<MomentShot> shots, final float progress) {
    MomentShot from = shots.getFirst();
    for (final MomentShot to : shots) {
      if (progress <= to.at()) {
        final float span = to.at() - from.at();
        final float t = span <= 0.0F ? 1.0F : (progress - from.at()) / span;
        final float eased = t * t * (3.0F - 2.0F * t);
        return new MomentShot(
            progress,
            MathHelper.lerp(eased, from.bearing(), to.bearing()),
            MathHelper.lerp(eased, from.pitch(), to.pitch()),
            MathHelper.lerp(eased, from.distance(), to.distance()),
            MathHelper.lerp(eased, from.lift(), to.lift()),
            MathHelper.lerp(eased, from.ahead(), to.ahead()));
      }
      from = to;
    }
    return shots.getLast();
  }
}
