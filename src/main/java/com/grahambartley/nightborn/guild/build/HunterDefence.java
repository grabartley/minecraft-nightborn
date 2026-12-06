package com.grahambartley.nightborn.guild.build;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record HunterDefence(int threatMemoryTicks, float threatNearPlayer) {

  public static final int MOST_MEMORY_TICKS = 1200;
  public static final float MOST_BLOCKS = 32.0F;

  public static final HunterDefence PLAIN = new HunterDefence(100, 12.0F);

  public static final MapCodec<HunterDefence> MAP_CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      Codec.intRange(0, MOST_MEMORY_TICKS)
                          .fieldOf("threat_memory_ticks")
                          .forGetter(HunterDefence::threatMemoryTicks),
                      Codec.floatRange(0.0F, MOST_BLOCKS)
                          .fieldOf("threat_near_player")
                          .forGetter(HunterDefence::threatNearPlayer))
                  .apply(instance, HunterDefence::new));
}
