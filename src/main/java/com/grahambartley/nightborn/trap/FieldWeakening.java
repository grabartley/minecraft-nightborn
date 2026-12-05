package com.grahambartley.nightborn.trap;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;

public record FieldWeakening(String source, String cue, Optional<Integer> strength) {

  public static final Codec<FieldWeakening> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.string(1, 64).fieldOf("source").forGetter(FieldWeakening::source),
                      Codec.string(1, 128).fieldOf("cue").forGetter(FieldWeakening::cue),
                      Codec.intRange(1, 100)
                          .optionalFieldOf("strength")
                          .forGetter(FieldWeakening::strength))
                  .apply(instance, FieldWeakening::new));

  public int strength(final int raisedCrucifix) {
    return strength.orElse(raisedCrucifix);
  }
}
