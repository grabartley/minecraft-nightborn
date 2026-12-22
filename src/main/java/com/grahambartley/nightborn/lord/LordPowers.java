package com.grahambartley.nightborn.lord;

import com.grahambartley.nightborn.skill.PowerKinds;

public final class LordPowers {

  private LordPowers() {}

  public static void register() {
    PowerKinds.register("rally", RallyPower.class, RallyPower.CODEC);
    PowerKinds.register("summon", SummonPower.class, SummonPower.CODEC);
  }
}
