package com.grahambartley.nightborn.render;

import com.grahambartley.nightborn.batform.BatFlightModel;
import com.grahambartley.nightborn.movement.SpeedSmoother;

public final class BatLean {

  public static final String CLIP = "lean";
  public static final String VARIABLE = "variable.bat_lean";

  private final SpeedSmoother speed = new SpeedSmoother();

  public double observe(final long tick, final boolean aloft, final double horizontalSpeed) {
    speed.observe(tick, aloft ? horizontalSpeed : 0.0);
    return Math.min(1.0, speed.speed() / BatFlightModel.SPRINT_SPEED);
  }
}
