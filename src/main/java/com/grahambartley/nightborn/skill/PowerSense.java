package com.grahambartley.nightborn.skill;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringIdentifiable;

public enum PowerSense implements StringIdentifiable {
  EYES("eyes"),
  VOICE("voice");

  public static final Codec<PowerSense> CODEC = StringIdentifiable.createCodec(PowerSense::values);

  private final String name;

  PowerSense(final String name) {
    this.name = name;
  }

  @Override
  public String asString() {
    return name;
  }
}
