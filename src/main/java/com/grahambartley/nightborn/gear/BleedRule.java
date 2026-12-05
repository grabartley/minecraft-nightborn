package com.grahambartley.nightborn.gear;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record BleedRule(int bleedSeconds, int afterBlows, int blowWindowSeconds) {

  public static final int MOST_SECONDS = 600;
  public static final int MOST_BLOWS = 20;
  static final int TICKS_PER_SECOND = 20;

  public static final Codec<BleedRule> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.intRange(1, MOST_SECONDS)
                          .fieldOf("bleed_seconds")
                          .forGetter(BleedRule::bleedSeconds),
                      Codec.intRange(1, MOST_BLOWS)
                          .fieldOf("bleed_after_blows")
                          .forGetter(BleedRule::afterBlows),
                      Codec.intRange(1, MOST_SECONDS)
                          .fieldOf("bleed_blow_window_seconds")
                          .forGetter(BleedRule::blowWindowSeconds))
                  .apply(instance, BleedRule::new));

  public int bleedTicks() {
    return bleedSeconds * TICKS_PER_SECOND;
  }

  public int blowWindowTicks() {
    return blowWindowSeconds * TICKS_PER_SECOND;
  }
}
