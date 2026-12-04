package com.grahambartley.nightborn.gear;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record HunterWeapon(double windowMultiplier, float vampireDamage) {

  public static final double MOST_MULTIPLIER = 10.0;
  public static final float MOST_DAMAGE = 40.0F;

  public static final HunterWeapon PLAIN = new HunterWeapon(1.0, 0.0F);

  public static final Codec<HunterWeapon> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.doubleRange(1.0, MOST_MULTIPLIER)
                          .optionalFieldOf("window_multiplier", 1.0)
                          .forGetter(HunterWeapon::windowMultiplier),
                      Codec.floatRange(0.0F, MOST_DAMAGE)
                          .optionalFieldOf("vampire_damage", 0.0F)
                          .forGetter(HunterWeapon::vampireDamage))
                  .apply(instance, HunterWeapon::new));

  public float windowBlow(final float amount, final boolean window) {
    return window ? (float) (amount * windowMultiplier) : amount;
  }

  public float vampireBonus(final boolean vampire) {
    return vampire ? vampireDamage : 0.0F;
  }
}
