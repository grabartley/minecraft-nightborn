package com.grahambartley.nightborn.guild.build;

import com.grahambartley.nightborn.mob.brain.Mind;
import com.grahambartley.nightborn.mob.brain.Sharpness;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;

public record KitMind(
    Optional<Integer> thinkTicks,
    Optional<Sharpness> sharpness,
    Optional<Integer> maimedFleeChance) {

  public static final Codec<KitMind> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.intRange(1, HunterBuild.MOST_THINK_TICKS)
                          .optionalFieldOf("think_ticks")
                          .forGetter(KitMind::thinkTicks),
                      Sharpness.CODEC.optionalFieldOf("sharpness").forGetter(KitMind::sharpness),
                      Codec.intRange(0, 100)
                          .optionalFieldOf("maimed_flee_chance")
                          .forGetter(KitMind::maimedFleeChance))
                  .apply(instance, KitMind::new));

  public Mind over(final Mind ranked) {
    return new Mind(
        thinkTicks.orElse(ranked.thinkTicks()),
        sharpness.orElse(ranked.sharpness()),
        ranked.disposition());
  }

  public int fleeChance(final int ranked) {
    return maimedFleeChance.orElse(ranked);
  }
}
