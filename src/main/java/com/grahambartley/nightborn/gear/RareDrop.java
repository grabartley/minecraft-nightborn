package com.grahambartley.nightborn.gear;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.util.Identifier;

public record RareDrop(
    float chance,
    float leastDurability,
    float mostDurability,
    Optional<Identifier> pattern,
    float patternChance) {

  public static final Codec<RareDrop> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(0.0F, 1.0F)
                          .optionalFieldOf("chance", 0.0F)
                          .forGetter(RareDrop::chance),
                      Codec.floatRange(0.0F, 1.0F)
                          .optionalFieldOf("least_durability", 1.0F)
                          .forGetter(RareDrop::leastDurability),
                      Codec.floatRange(0.0F, 1.0F)
                          .optionalFieldOf("most_durability", 1.0F)
                          .forGetter(RareDrop::mostDurability),
                      Identifier.CODEC.optionalFieldOf("pattern").forGetter(RareDrop::pattern),
                      Codec.floatRange(0.0F, 1.0F)
                          .optionalFieldOf("pattern_chance", 0.0F)
                          .forGetter(RareDrop::patternChance))
                  .apply(instance, RareDrop::new));

  public boolean dropsWeapon(final float roll) {
    return roll < chance;
  }

  public boolean dropsPattern(final float roll) {
    return pattern.isPresent() && roll < patternChance;
  }

  public int damageLeft(final int maxDamage, final float roll) {
    final float least = Math.min(leastDurability, mostDurability);
    final float most = Math.max(leastDurability, mostDurability);
    final int left = Math.round(maxDamage * (least + (most - least) * roll));
    return Math.clamp(maxDamage - Math.max(1, left), 0, Math.max(0, maxDamage - 1));
  }
}
