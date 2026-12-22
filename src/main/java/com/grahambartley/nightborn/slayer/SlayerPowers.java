package com.grahambartley.nightborn.slayer;

import com.grahambartley.nightborn.skill.PowerGroup;
import com.grahambartley.nightborn.skill.PowerKinds;

public final class SlayerPowers {

  static final PowerGroup ONE_ONLY =
      new PowerGroup("A power guards, throws a stake or fires a crossbow, one only");

  private SlayerPowers() {}

  public static void register() {
    PowerKinds.register("dash", DashPower.class, DashPower.CODEC);
    PowerKinds.register("lunge", LungePower.class, LungePower.CODEC);
    PowerKinds.register("riposte", GuardPower.class, GuardPower.CODEC);
    PowerKinds.register("stake_throw", StakeThrowPower.class, StakeThrowPower.CODEC);
    PowerKinds.register("quick_shot", QuickShotPower.class, QuickShotPower.CODEC);
  }
}
