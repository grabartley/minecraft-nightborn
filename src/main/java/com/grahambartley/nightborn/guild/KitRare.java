package com.grahambartley.nightborn.guild;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.Identifier;

public record KitRare(Identifier item, float chance, List<Identifier> ranks, int refills) {

  public static final int MOST_REFILLS = 64;

  public static final Codec<KitRare> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Identifier.CODEC.fieldOf("item").forGetter(KitRare::item),
                      Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(KitRare::chance),
                      Identifier.CODEC.listOf().fieldOf("ranks").forGetter(KitRare::ranks),
                      Codec.intRange(0, MOST_REFILLS)
                          .optionalFieldOf("refills", 0)
                          .forGetter(KitRare::refills))
                  .apply(instance, KitRare::new));

  public KitRare(final Identifier item, final float chance, final List<Identifier> ranks) {
    this(item, chance, ranks, 0);
  }

  public boolean carried(final float roll) {
    return roll < chance;
  }

  public boolean wields(final Optional<Identifier> rank) {
    return rank.filter(ranks::contains).isPresent();
  }
}
