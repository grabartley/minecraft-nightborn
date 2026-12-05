package com.grahambartley.nightborn.trick;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

public record ChangeStrike(float damage, double reach) {

  public static final Codec<ChangeStrike> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(0.0F, FormStats.MOST_DAMAGE)
                          .fieldOf("damage")
                          .forGetter(ChangeStrike::damage),
                      Codec.doubleRange(0.0, FormStats.MOST_REACH)
                          .optionalFieldOf("reach", 0.0)
                          .forGetter(ChangeStrike::reach))
                  .apply(instance, ChangeStrike::new));

  public static final PacketCodec<ByteBuf, ChangeStrike> PACKET_CODEC =
      PacketCodec.tuple(
          PacketCodecs.FLOAT,
          ChangeStrike::damage,
          PacketCodecs.DOUBLE,
          ChangeStrike::reach,
          ChangeStrike::new);
}
