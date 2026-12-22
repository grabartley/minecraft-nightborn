package com.grahambartley.nightborn.faith;

import com.grahambartley.nightborn.skill.PowerGroup;
import com.grahambartley.nightborn.skill.PowerKinds;

public final class FaithPowers {

  static final PowerGroup ONE_ONLY =
      new PowerGroup("A power prays, rebukes, blesses or lights a weapon, one only");

  private FaithPowers() {}

  public static void register() {
    PowerKinds.register("prayer", PrayerPower.class, PrayerPower.CODEC);
    PowerKinds.register("rebuke", RebukePower.class, RebukePower.CODEC);
    PowerKinds.register("blessing", BlessingPower.class, BlessingPower.CODEC);
    PowerKinds.register("blood_fire", KindlePower.class, KindlePower.CODEC);
  }
}
