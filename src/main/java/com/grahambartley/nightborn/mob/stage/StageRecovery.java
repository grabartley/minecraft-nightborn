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
                          .optionalFieldOf("recover_below", 0)
                          .forGetter(StageRecovery::below),
                      Codec.intRange(0, 100)
                          .optionalFieldOf("recover_gain", 0)
                          .forGetter(StageRecovery::gain),
                      Codec.intRange(0, MOST_SECONDS)
                          .optionalFieldOf("recover_seconds", 0)
                          .forGetter(StageRecovery::seconds),
                      Codec.intRange(0, MOST_SECONDS)
                          .optionalFieldOf("recover_rest_seconds", 0)
                          .forGetter(StageRecovery::restSeconds),
                      Codec.intRange(0, MOST_BLOCKS)
                          .optionalFieldOf("recover_near", 0)
                          .forGetter(StageRecovery::near),
                      Codec.intRange(0, MOST_BLOCKS)
                          .optionalFieldOf("recover_far", 0)
                          .forGetter(StageRecovery::far),
                      Codec.intRange(0, MOST_BLOCKS)
                          .optionalFieldOf("recover_clear", 0)
                          .forGetter(StageRecovery::clear))
                  .apply(instance, StageRecovery::new));

  public boolean recovers() {
    return seconds > 0;
  }
}
