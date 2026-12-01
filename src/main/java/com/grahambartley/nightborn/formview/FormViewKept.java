package com.grahambartley.nightborn.formview;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;

public record FormViewKept(
    float darkness, Optional<FormViewWash> wash, Optional<FormViewReach> reach) {

  public static final Codec<FormViewKept> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(0.0F, 1.0F)
                          .optionalFieldOf("darkness", 0.0F)
                          .forGetter(FormViewKept::darkness),
                      FormViewWash.CODEC.optionalFieldOf("wash").forGetter(FormViewKept::wash),
                      FormViewReach.CODEC.optionalFieldOf("reach").forGetter(FormViewKept::reach))
                  .apply(instance, FormViewKept::new));

  public FormView on(final FormView view) {
    return new FormView(
        view.form(),
        view.priority(),
        view.fadeInTicks(),
        view.fadeOutTicks(),
        darkness,
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        wash,
        reach,
        Optional.empty());
  }
}
