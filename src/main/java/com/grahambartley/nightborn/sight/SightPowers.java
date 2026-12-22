package com.grahambartley.nightborn.sight;

import com.grahambartley.nightborn.skill.PowerKinds;

public final class SightPowers {

  private SightPowers() {}

  public static void register() {
    PowerKinds.register("sense", SensePower.class, SensePower.CODEC);
  }
}
