package com.grahambartley.nightborn.gear;

import com.grahambartley.nightborn.trick.TrickForm;
import com.grahambartley.nightborn.trick.TrickForms;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;

public record HunterWeapon(
    double windowMultiplier,
    float vampireDamage,
    Optional<TrickForms> trick,
    Optional<BleedRule> bleed,
    Optional<SmokeRule> smoke,
    Optional<RareDrop> drop) {

  public static final double MOST_MULTIPLIER = 10.0;
  public static final float MOST_DAMAGE = 40.0F;

  public static final HunterWeapon PLAIN =
      new HunterWeapon(
          1.0, 0.0F, Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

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
                          .forGetter(HunterWeapon::vampireDamage),
                      TrickForms.CODEC.optionalFieldOf("forms").forGetter(HunterWeapon::trick),
                      BleedRule.CODEC.optionalFieldOf("bleed").forGetter(HunterWeapon::bleed),
                      SmokeRule.CODEC.optionalFieldOf("smoke").forGetter(HunterWeapon::smoke),
                      RareDrop.CODEC.optionalFieldOf("drop").forGetter(HunterWeapon::drop))
                  .apply(instance, HunterWeapon::new));

  public HunterWeapon(final double windowMultiplier, final float vampireDamage) {
    this(
        windowMultiplier,
        vampireDamage,
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        Optional.empty());
  }

  public HunterWeapon in(final TrickForm form) {
    return trick
        .map(forms -> forms.of(form))
        .map(
            stats ->
                new HunterWeapon(
                    stats.windowMultiplier(), stats.vampireDamage(), trick, bleed, smoke, drop))
        .orElse(this);
  }

  public float windowBlow(final float amount) {
    return (float) (amount * windowMultiplier);
  }

  public float vampireBonus(final boolean vampire) {
    return vampire ? vampireDamage : 0.0F;
  }
}
