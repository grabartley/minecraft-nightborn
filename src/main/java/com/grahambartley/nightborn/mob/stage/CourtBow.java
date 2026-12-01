package com.grahambartley.nightborn.mob.stage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record CourtBow(double reach, String clip, int ticks, int cooldownSeconds) {

  public static final CourtBow PLAIN = new CourtBow(3.0, "mourn", 50, 90);

  public static final Codec<CourtBow> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.doubleRange(1.0, 8.0)
                          .optionalFieldOf("reach", PLAIN.reach)
                          .forGetter(CourtBow::reach),
                      Codec.STRING.optionalFieldOf("clip", PLAIN.clip).forGetter(CourtBow::clip),
                      Codec.intRange(10, 200)
                          .optionalFieldOf("ticks", PLAIN.ticks)
                          .forGetter(CourtBow::ticks),
                      Codec.intRange(1, 1200)
                          .optionalFieldOf("cooldown_seconds", PLAIN.cooldownSeconds)
                          .forGetter(CourtBow::cooldownSeconds))
                  .apply(instance, CourtBow::new));

  public int cooldownTicks() {
    return cooldownSeconds * 20;
  }
}
