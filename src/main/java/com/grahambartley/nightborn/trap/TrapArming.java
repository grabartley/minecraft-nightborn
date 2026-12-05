package com.grahambartley.nightborn.trap;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;

public record TrapArming(int ticks, Optional<Integer> rushedTicks, float rushedWithin) {

  public static final MapCodec<TrapArming> MAP_CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      Codec.intRange(0, 400)
                          .optionalFieldOf("arm_ticks", 0)
                          .forGetter(TrapArming::ticks),
                      Codec.intRange(0, 400)
                          .optionalFieldOf("rushed_arm_ticks")
                          .forGetter(TrapArming::rushedTicks),
                      Codec.floatRange(0.0F, 16.0F)
                          .optionalFieldOf("rushed_within", 0.0F)
                          .forGetter(TrapArming::rushedWithin))
                  .apply(instance, TrapArming::new));

  public boolean rushes() {
    return rushedTicks.isPresent() && rushedWithin > 0.0F;
  }

  public int ticks(final boolean vampireNear) {
    return vampireNear && rushes() ? rushedTicks.orElseThrow() : ticks;
  }
}
