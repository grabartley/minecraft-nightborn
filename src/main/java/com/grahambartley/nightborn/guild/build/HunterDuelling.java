package com.grahambartley.nightborn.guild.build;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Optional;
import net.minecraft.util.Identifier;

public record HunterDuelling(
    Map<Identifier, Integer> openWaitTicks,
    float openWithin,
    float openDistance,
    float reloadBeyond,
    int finishGiveUpHits) {

  public static final int MOST_WAIT_TICKS = 200;
  public static final float MOST_BLOCKS = 32.0F;
  public static final int MOST_HITS = 20;

  public static final HunterDuelling PLAIN = new HunterDuelling(Map.of(), 0.0F, 0.0F, 0.0F, 0);

  public static final MapCodec<HunterDuelling> MAP_CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      Codec.unboundedMap(Identifier.CODEC, Codec.intRange(0, MOST_WAIT_TICKS))
                          .optionalFieldOf("open_wait_ticks", Map.of())
                          .forGetter(HunterDuelling::openWaitTicks),
                      Codec.floatRange(0.0F, MOST_BLOCKS)
                          .optionalFieldOf("open_within", 0.0F)
                          .forGetter(HunterDuelling::openWithin),
                      Codec.floatRange(0.0F, MOST_BLOCKS)
                          .optionalFieldOf("open_distance", 0.0F)
                          .forGetter(HunterDuelling::openDistance),
                      Codec.floatRange(0.0F, MOST_BLOCKS)
                          .optionalFieldOf("reload_beyond", 0.0F)
                          .forGetter(HunterDuelling::reloadBeyond),
                      Codec.intRange(0, MOST_HITS)
                          .optionalFieldOf("finish_give_up_hits", 0)
                          .forGetter(HunterDuelling::finishGiveUpHits))
                  .apply(instance, HunterDuelling::new));

  public HunterDuelling {
    openWaitTicks = Map.copyOf(openWaitTicks);
  }

  public int openWaitTicks(final Optional<Identifier> rank) {
    return rank.map(id -> openWaitTicks.getOrDefault(id, 0)).orElse(0);
  }
}
