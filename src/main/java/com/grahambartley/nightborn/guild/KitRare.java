package com.grahambartley.nightborn.guild;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.Identifier;

public record KitRare(
    Identifier item,
    float chance,
    List<Identifier> ranks,
    Optional<Identifier> inPlaceOf,
    int refills) {

  public static final int NONE = -1;
  public static final int MOST_REFILLS = 64;

  public static final Codec<KitRare> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Identifier.CODEC.fieldOf("item").forGetter(KitRare::item),
                      Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(KitRare::chance),
                      Identifier.CODEC.listOf().fieldOf("ranks").forGetter(KitRare::ranks),
                      Identifier.CODEC.optionalFieldOf("in_place_of").forGetter(KitRare::inPlaceOf),
                      Codec.intRange(0, MOST_REFILLS)
                          .optionalFieldOf("refills", 0)
                          .forGetter(KitRare::refills))
                  .apply(instance, KitRare::new));

  public KitRare(final Identifier item, final float chance, final List<Identifier> ranks) {
    this(item, chance, ranks, Optional.empty(), 0);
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

  public static boolean fits(final List<KitRare> rares) {
    double total = 0.0;
    for (final KitRare rare : rares) {
      total += rare.chance();
    }
    return total <= 1.0 + 1.0E-6;
  }

  KitRare withChance(final float chance) {
    return new KitRare(item, chance, ranks, inPlaceOf, refills);
  }

  public boolean wields(final Optional<Identifier> rank) {
    return rank.filter(ranks::contains).isPresent();
  }
}
