package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.moment.MomentStance;
import java.util.Optional;
import java.util.function.ToDoubleFunction;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

final class MasterStance {

  static final double REACHED = 0.1;

  @Nullable private MomentStance.Place place;
  private int walkTicks;

  void take(final MomentStance.Place stance, final int ticksToWalk) {
    place = stance;
    walkTicks = Math.max(0, ticksToWalk);
  }

  void leave() {
    place = null;
    walkTicks = 0;
  }

  boolean taken() {
    return place != null;
  }

  Optional<MomentStance.Place> held(final ToDoubleFunction<Vec3d> distanceSq) {
    if (place == null) {
      return Optional.empty();
    }
    if (walkTicks > 0) {
      walkTicks--;
    }
    if (walkTicks > 0 && distanceSq.applyAsDouble(place.spot()) > REACHED * REACHED) {
      return Optional.empty();
    }
    walkTicks = 0;
    return Optional.of(place);
  }
}
