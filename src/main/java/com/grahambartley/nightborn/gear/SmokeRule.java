package com.grahambartley.nightborn.gear;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record SmokeRule(
    double radius, int ticks, int strength, int lingerTicks, int limit, int incenseSwings) {

  public static final double MOST_RADIUS = 8.0;
  public static final int MOST_TICKS = 1200;
  public static final int MOST_STRENGTH = 100;
  public static final int MOST_LIMIT = 16;
  public static final int MOST_SWINGS = 1000;

  public static final Codec<SmokeRule> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.doubleRange(0.25, MOST_RADIUS)
                          .fieldOf("smoke_radius")
                          .forGetter(SmokeRule::radius),
                      Codec.intRange(1, MOST_TICKS)
                          .fieldOf("smoke_ticks")
                          .forGetter(SmokeRule::ticks),
                      Codec.intRange(1, MOST_STRENGTH)
                          .fieldOf("smoke_strength")
                          .forGetter(SmokeRule::strength),
                      Codec.intRange(1, MOST_TICKS)
                          .fieldOf("smoke_linger_ticks")
                          .forGetter(SmokeRule::lingerTicks),
                      Codec.intRange(1, MOST_LIMIT)
                          .fieldOf("smoke_limit")
                          .forGetter(SmokeRule::limit),
                      Codec.intRange(1, MOST_SWINGS)
                          .fieldOf("incense_swings")
                          .forGetter(SmokeRule::incenseSwings))
                  .apply(instance, SmokeRule::new));
}
