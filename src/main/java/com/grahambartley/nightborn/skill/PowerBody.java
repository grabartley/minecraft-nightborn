package com.grahambartley.nightborn.skill;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

public record PowerBody(Optional<String> clip, List<PowerSense> needs) {

  public static final Codec<List<PowerSense>> NEEDS_CODEC =
      PowerSense.CODEC.listOf().validate(PowerBody::distinct);

  public static final MapCodec<PowerBody> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      Codec.STRING.optionalFieldOf("clip").forGetter(PowerBody::clip),
                      NEEDS_CODEC.optionalFieldOf("needs", List.of()).forGetter(PowerBody::needs))
                  .apply(instance, PowerBody::new));

  public PowerBody {
    needs = List.copyOf(needs);
  }

  public boolean needsAHead() {
    return !needs.isEmpty();
  }

  static DataResult<List<PowerSense>> distinct(final List<PowerSense> needs) {
    return new HashSet<>(needs).size() == needs.size()
        ? DataResult.success(needs)
        : DataResult.error(() -> "needs names a sense more than once: " + needs);
  }
}
