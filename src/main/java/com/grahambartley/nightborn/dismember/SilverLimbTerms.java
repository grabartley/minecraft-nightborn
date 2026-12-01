package com.grahambartley.nightborn.dismember;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Optional;
import net.minecraft.util.Identifier;

public record SilverLimbTerms(
    float strikeBonus,
    int swornPrice,
    int unswornPrice,
    float campFitChance,
    Map<Identifier, Float> spawnChance) {

  public static final SilverLimbTerms DEFAULT =
      new SilverLimbTerms(
          2.0F,
          24,
          40,
          0.5F,
          Map.of(
              Identifier.of("nightborn", "veteran"), 0.1F,
              Identifier.of("nightborn", "master"), 0.25F));

  private static final Codec<Float> CHANCE = Codec.floatRange(0.0F, 1.0F);
  private static final Codec<Integer> PRICE = Codec.intRange(0, 64);

  public static final Codec<SilverLimbTerms> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(0.0F, 20.0F)
                          .fieldOf("strike_bonus")
                          .forGetter(SilverLimbTerms::strikeBonus),
                      PRICE.fieldOf("sworn_price").forGetter(SilverLimbTerms::swornPrice),
                      PRICE.fieldOf("unsworn_price").forGetter(SilverLimbTerms::unswornPrice),
                      CHANCE.fieldOf("camp_fit_chance").forGetter(SilverLimbTerms::campFitChance),
                      Codec.unboundedMap(Identifier.CODEC, CHANCE)
                          .optionalFieldOf("spawn_chance", Map.of())
                          .forGetter(SilverLimbTerms::spawnChance))
                  .apply(instance, SilverLimbTerms::new));

  public SilverLimbTerms {
    spawnChance = Map.copyOf(spawnChance);
  }

  public int price(final boolean sworn) {
    return sworn ? swornPrice : unswornPrice;
  }

  public float spawnChance(final Optional<Identifier> rank) {
    return rank.map(id -> spawnChance.getOrDefault(id, 0.0F)).orElse(0.0F);
  }
}
