package com.grahambartley.nightborn.slayer;

public final class SlayerFeatures {

  private SlayerFeatures() {}

  public static void register() {
    SlayerPowers.register();
    SlayerEntities.initialize();
    SlayerMarks.register();
    Charges.register();
    Dashes.register();
    Guards.register();
    Stands.register();
    SlayerBlows.register();
  }
}
