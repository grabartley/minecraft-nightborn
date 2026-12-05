package com.grahambartley.nightborn.trick;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

public record FormStats(
    float damage,
    float vampireDamage,
    int attackTicks,
    double reach,
    boolean sweep,
    double windowMultiplier,
    ChangeStrike changeStrike) {

  public static final float MOST_DAMAGE = 40.0F;
  public static final int MOST_TICKS = 200;
  public static final double MOST_REACH = 8.0;
  public static final double MOST_MULTIPLIER = 10.0;

  public static final Codec<FormStats> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(1.0F, MOST_DAMAGE)
                          .fieldOf("damage")
                          .forGetter(FormStats::damage),
                      Codec.floatRange(0.0F, MOST_DAMAGE)
                          .optionalFieldOf("vampire_damage", 0.0F)
                          .forGetter(FormStats::vampireDamage),
                      Codec.intRange(1, MOST_TICKS)
                          .fieldOf("attack_ticks")
                          .forGetter(FormStats::attackTicks),
                      Codec.doubleRange(0.0, MOST_REACH)
                          .optionalFieldOf("reach", 0.0)
                          .forGetter(FormStats::reach),
                      Codec.BOOL.optionalFieldOf("sweep", false).forGetter(FormStats::sweep),
                      Codec.doubleRange(1.0, MOST_MULTIPLIER)
                          .optionalFieldOf("window_multiplier", 1.0)
                          .forGetter(FormStats::windowMultiplier),
                      ChangeStrike.CODEC
                          .fieldOf("change_strike")
                          .forGetter(FormStats::changeStrike))
                  .apply(instance, FormStats::new));

  public static final PacketCodec<ByteBuf, FormStats> PACKET_CODEC = PacketCodecs.codec(CODEC);
}
