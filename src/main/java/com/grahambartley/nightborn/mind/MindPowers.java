package com.grahambartley.nightborn.mind;

import com.grahambartley.nightborn.skill.PowerKinds;

public final class MindPowers {

  private MindPowers() {}

  public static void register() {
    PowerKinds.register("mesmerise", MesmerisePower.class, MesmerisePower.CODEC);
    PowerKinds.register("mass_gaze", MassGazePower.class, MassGazePower.CODEC);
    PowerKinds.register("command", CommandPower.class, CommandPower.CODEC);
    PowerKinds.register("dread", DreadPower.class, DreadPower.CODEC);
    PowerKinds.register("glamour", GlamourPower.class, GlamourPower.CODEC);
  }
}
