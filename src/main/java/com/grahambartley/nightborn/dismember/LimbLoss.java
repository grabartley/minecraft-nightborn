package com.grahambartley.nightborn.dismember;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringIdentifiable;

public enum LimbLoss implements StringIdentifiable {
  ONE_LEG("one_leg"),
  BOTH_LEGS("both_legs"),
  CRAWL_ONE_ARM("crawl_one_arm"),
  CRAWL_NO_ARMS("crawl_no_arms"),
  MAIN_ARM("main_arm"),
  OFF_ARM("off_arm"),
  BOTH_ARMS("both_arms"),
  SILVER_LEG("silver_leg"),
  SILVER_ARM("silver_arm");

  public static final Codec<LimbLoss> CODEC = StringIdentifiable.createCodec(LimbLoss::values);

  private final String name;

  LimbLoss(final String name) {
    this.name = name;
  }

  @Override
  public String asString() {
    return name;
  }
}
