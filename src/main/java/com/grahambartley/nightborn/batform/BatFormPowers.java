package com.grahambartley.nightborn.batform;

import com.grahambartley.nightborn.skill.PowerKinds;

public final class BatFormPowers {

  private BatFormPowers() {}

  public static void register() {
    PowerKinds.register("bat_form", BatFormPower.class, BatFormPower.CODEC);
    PowerKinds.register("winged_form", WingedFormPower.class, WingedFormPower.CODEC);
  }
}
