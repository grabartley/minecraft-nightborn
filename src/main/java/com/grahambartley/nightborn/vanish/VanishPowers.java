package com.grahambartley.nightborn.vanish;

import com.grahambartley.nightborn.skill.PowerKinds;

public final class VanishPowers {

  private VanishPowers() {}

  public static void register() {
    PowerKinds.register("vanish", VanishPower.class, VanishPower.CODEC);
  }
}
