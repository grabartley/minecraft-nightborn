package com.grahambartley.nightborn.render;

import com.grahambartley.nightborn.batform.BatFlightModel;

public enum BatFormPose {
  HANG,
  REST,
  WALK,
  RUN,
  FLY,
  SWOOP;

  static final float WALK_SWING = 0.05F;

  public static BatFormPose of(
      final boolean hanging,
      final boolean onGround,
      final float limbSwingAmount,
      final boolean sprinting) {
    if (hanging) {
      return HANG;
    }
    if (onGround) {
      if (limbSwingAmount <= WALK_SWING) {
        return REST;
      }
      return sprinting ? RUN : WALK;
    }
    return sprinting ? SWOOP : FLY;
  }

  public double clipSpeed() {
    return this == RUN ? BatFlightModel.groundSpeed(true) / BatFlightModel.groundSpeed(false) : 1.0;
  }
}
