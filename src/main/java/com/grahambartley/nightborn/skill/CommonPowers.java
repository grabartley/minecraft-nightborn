package com.grahambartley.nightborn.skill;

public final class CommonPowers {

  private CommonPowers() {}

  public static void register() {
    PowerKinds.register("leap", LeapPower.class, LeapPower.CODEC);
    PowerKinds.register("pounce", PouncePower.class, PouncePower.CODEC);
    PowerKinds.register("track", TrackPower.class, TrackPower.CODEC);
    PowerKinds.register("heal", HealPower.class, HealPower.CODEC);
    PowerKinds.register("boost", BoostPower.class, BoostPower.CODEC);
    PowerKinds.register("frees", FreePower.class, FreePower.CODEC);
  }
}
