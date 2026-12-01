package com.grahambartley.nightborn.formview;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record FormViewReach(float near, float far) {

  public static final FormViewReach NONE = new FormViewReach(0.0F, 0.0F);

  private static final Codec<Float> BLOCKS = Codec.floatRange(0.0F, 256.0F);

  public static final Codec<FormViewReach> CODEC =
      RecordCodecBuilder.<FormViewReach>create(
              instance ->
                  instance
                      .group(
                          BLOCKS.fieldOf("near").forGetter(FormViewReach::near),
                          BLOCKS.fieldOf("far").forGetter(FormViewReach::far))
                      .apply(instance, FormViewReach::new))
          .validate(FormViewReach::check);

  static DataResult<FormViewReach> check(final FormViewReach reach) {
    return reach.far > reach.near
        ? DataResult.success(reach)
        : DataResult.error(
            () ->
                "reach far "
                    + reach.far
                    + " must lie past near "
                    + reach.near
                    + ", or the world would cut off with no fade");
  }
}
