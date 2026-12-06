package com.grahambartley.nightborn.mob.stage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record StageBody(double health, double speed, double damage, boolean sweeps, double beset) {

  public static final StageBody SAME = new StageBody(0.0, 0.0, 0.0, false, 0.0);

  static final double MIN = -0.9;
  static final double MAX = 30.0;
  static final double MOST_BESET = 5.0;

  public static final Codec<StageBody> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.doubleRange(MIN, MAX)
                          .optionalFieldOf("health", 0.0)
                          .forGetter(StageBody::health),
                      Codec.doubleRange(MIN, MAX)
                          .optionalFieldOf("speed", 0.0)
                          .forGetter(StageBody::speed),
                      Codec.doubleRange(MIN, MAX)
                          .optionalFieldOf("damage", 0.0)
                          .forGetter(StageBody::damage),
                      Codec.BOOL.optionalFieldOf("sweeps", false).forGetter(StageBody::sweeps),
                      Codec.doubleRange(0.0, MOST_BESET)
                          .optionalFieldOf("beset", 0.0)
                          .forGetter(StageBody::beset))
                  .apply(instance, StageBody::new));

  public float besetScale(final int foes) {
    return foes <= 1 || beset <= 0.0 ? 1.0F : (float) (1.0 / (1.0 + (foes - 1) * beset));
  }
}
