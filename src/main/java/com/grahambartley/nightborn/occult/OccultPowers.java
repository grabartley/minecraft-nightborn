package com.grahambartley.nightborn.occult;

import com.grahambartley.nightborn.skill.PowerKinds;

public final class OccultPowers {

  private OccultPowers() {}

  public static void register() {
    PowerKinds.register("hex", HexPower.class, HexPower.CODEC);
    PowerKinds.register("familiar", FamiliarPower.class, FamiliarPower.CODEC);
    PowerKinds.register("fog", FogPower.class, FogPower.CODEC);
    PowerKinds.register("circle", CirclePower.class, CirclePower.CODEC);
    PowerKinds.register("swarm", SwarmPower.class, SwarmPower.CODEC);
    PowerKinds.register("shadow_step", ShadowStepPower.class, ShadowStepPower.CODEC);
    PowerKinds.register("mist", MistPower.class, MistPower.CODEC);
  }
}
