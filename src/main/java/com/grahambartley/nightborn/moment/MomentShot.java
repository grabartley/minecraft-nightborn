package com.grahambartley.nightborn.moment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record MomentShot(
    float at, float bearing, float pitch, float distance, float lift, float ahead) {

  public static final Codec<MomentShot> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(0.0F, 1.0F).fieldOf("at").forGetter(MomentShot::at),
                      Codec.floatRange(-360.0F, 360.0F)
                          .fieldOf("bearing")
                          .forGetter(MomentShot::bearing),
                      Codec.floatRange(-89.0F, 89.0F).fieldOf("pitch").forGetter(MomentShot::pitch),
                      Codec.floatRange(0.5F, 16.0F)
                          .fieldOf("distance")
                          .forGetter(MomentShot::distance),
                      Codec.floatRange(-2.0F, 2.0F)
                          .optionalFieldOf("lift", 0.0F)
                          .forGetter(MomentShot::lift),
                      Codec.floatRange(-4.0F, 4.0F)
                          .optionalFieldOf("ahead", 0.0F)
                          .forGetter(MomentShot::ahead))
                  .apply(instance, MomentShot::new));
}
