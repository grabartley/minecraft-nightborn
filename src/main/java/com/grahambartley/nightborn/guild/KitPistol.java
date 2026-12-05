package com.grahambartley.nightborn.guild;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.util.Identifier;

public record KitPistol(
    Identifier item, float chance, int rounds, Identifier round, Optional<Identifier> raidRound) {

  public static final int MOST_ROUNDS = 64;

  public static final Codec<KitPistol> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Identifier.CODEC.fieldOf("item").forGetter(KitPistol::item),
                      Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(KitPistol::chance),
                      Codec.intRange(1, MOST_ROUNDS).fieldOf("rounds").forGetter(KitPistol::rounds),
                      Identifier.CODEC.fieldOf("round").forGetter(KitPistol::round),
                      Identifier.CODEC
                          .optionalFieldOf("raid_round")
                          .forGetter(KitPistol::raidRound))
                  .apply(instance, KitPistol::new));

  public boolean carried(final float roll) {
    return roll < chance;
  }

  public Identifier roundFor(final boolean silverRaid) {
    return silverRaid ? raidRound.orElse(round) : round;
  }
}
