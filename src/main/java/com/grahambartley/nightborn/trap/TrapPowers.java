package com.grahambartley.nightborn.trap;

import com.grahambartley.nightborn.skill.PowerKinds;

public final class TrapPowers {

  private TrapPowers() {}

  public static void register() {
    PowerKinds.register("trap", TrapPower.class, TrapPower.CODEC);
    PowerKinds.register("net", NetPower.class, NetPower.CODEC);
    PowerKinds.register("bait", BaitPower.class, BaitPower.CODEC);
    PowerKinds.register("field", FieldPower.class, FieldPower.CODEC);
  }
}
