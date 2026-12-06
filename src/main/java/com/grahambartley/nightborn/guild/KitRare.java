package com.grahambartley.nightborn.guild;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.Identifier;

public record KitRare(
    Identifier item, float chance, List<Identifier> ranks, Optional<Identifier> inPlaceOf) {

  public static final int NONE = -1;

  public static final Codec<KitRare> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Identifier.CODEC.fieldOf("item").forGetter(KitRare::item),
                      Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(KitRare::chance),
                      Identifier.CODEC.listOf().fieldOf("ranks").forGetter(KitRare::ranks),
                      Identifier.CODEC.optionalFieldOf("in_place_of").forGetter(KitRare::inPlaceOf))
                  .apply(instance, KitRare::new));

  public KitRare(final Identifier item, final float chance, final List<Identifier> ranks) {
    this(item, chance, ranks, Optional.empty());
  }

  public static int pick(final List<KitRare> rares, final float roll) {
    float below = 0.0F;
    for (int index = 0; index < rares.size(); index++) {
      below += rares.get(index).chance();
      if (roll < below) {
        return index;
      }
    }
    return NONE;
  }

  public boolean wields(final Optional<Identifier> rank) {
    return rank.filter(ranks::contains).isPresent();
  }

  public Identifier replaces(final Identifier mainHand) {
    return inPlaceOf.orElse(mainHand);
  }
}
