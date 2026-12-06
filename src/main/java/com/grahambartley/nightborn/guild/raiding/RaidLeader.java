package com.grahambartley.nightborn.guild.raiding;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import net.minecraft.util.Identifier;

public record RaidLeader(Identifier kit, Identifier rank) {

  public static final Codec<RaidLeader> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Identifier.CODEC.fieldOf("kit").forGetter(RaidLeader::kit),
                      Identifier.CODEC.fieldOf("rank").forGetter(RaidLeader::rank))
                  .apply(instance, RaidLeader::new));

  public Map<Identifier, Integer> rankOdds() {
    return Map.of(rank, 1);
  }
}
