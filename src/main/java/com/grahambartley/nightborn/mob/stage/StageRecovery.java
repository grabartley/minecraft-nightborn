package com.grahambartley.nightborn.mob.stage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record StageRecovery(
    int below, int gain, int seconds, int restSeconds, int near, int far, int clear) {

  public static final int MOST_SECONDS = 60;
  public static final int MOST_BLOCKS = 48;

  public static final StageRecovery NEVER = new StageRecovery(0, 0, 0, 0, 0, 0, 0);

  public static final MapCodec<StageRecovery> MAP_CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      Codec.intRange(0, 100)
                          .fieldOf("recover_below")
                          .forGetter(StageRecovery::below),
                      Codec.intRange(0, 100).fieldOf("recover_gain").forGetter(StageRecovery::gain),
                      Codec.intRange(0, MOST_SECONDS)
                          .fieldOf("recover_seconds")
                          .forGetter(StageRecovery::seconds),
                      Codec.intRange(0, MOST_SECONDS)
                          .fieldOf("recover_rest_seconds")
                          .forGetter(StageRecovery::restSeconds),
                      Codec.intRange(0, MOST_BLOCKS)
                          .fieldOf("recover_near")
                          .forGetter(StageRecovery::near),
                      Codec.intRange(0, MOST_BLOCKS)
                          .fieldOf("recover_far")
                          .forGetter(StageRecovery::far),
                      Codec.intRange(0, MOST_BLOCKS)
                          .fieldOf("recover_clear")
                          .forGetter(StageRecovery::clear))
                  .apply(instance, StageRecovery::new));

  public boolean recovers() {
    return seconds > 0;
  }
}
