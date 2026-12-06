package com.grahambartley.nightborn.guild;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.util.Identifier;

public record KitGun(
    Identifier item, float chance, int rounds, Identifier round, Optional<Identifier> raidRound) {

  public static final int MOST_ROUNDS = 64;

  public static final Codec<KitGun> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Identifier.CODEC.fieldOf("item").forGetter(KitGun::item),
                      Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(KitGun::chance),
                      Codec.intRange(1, MOST_ROUNDS).fieldOf("rounds").forGetter(KitGun::rounds),
                      Identifier.CODEC.fieldOf("round").forGetter(KitGun::round),
                      Identifier.CODEC.optionalFieldOf("raid_round").forGetter(KitGun::raidRound))
                  .apply(instance, KitGun::new));

  public boolean carried(final float roll) {
    return roll < chance;
  }

  public Identifier roundFor(final boolean silverRaid) {
    return silverRaid ? raidRound.orElse(round) : round;
  }
}
