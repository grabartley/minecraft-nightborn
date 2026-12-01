package com.grahambartley.nightborn.dismember;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

public record Regrow(int left, int total) {

  public static final Codec<Regrow> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.intRange(0, Integer.MAX_VALUE).fieldOf("left").forGetter(Regrow::left),
                      Codec.intRange(1, Integer.MAX_VALUE)
                          .fieldOf("total")
                          .forGetter(Regrow::total))
                  .apply(instance, Regrow::new));

  public static final PacketCodec<ByteBuf, Regrow> PACKET_CODEC =
      PacketCodec.tuple(
          PacketCodecs.VAR_INT, Regrow::left, PacketCodecs.VAR_INT, Regrow::total, Regrow::new);

  public Regrow {
    total = Math.max(1, total);
    left = Math.clamp(left, 0, total);
  }

  public static Regrow whole() {
    return new Regrow(0, 1);
  }

  public static Regrow start(final int total) {
    return new Regrow(total, total);
  }

  public Regrow advanced(final int ticks) {
    return new Regrow(left - Math.max(0, ticks), total);
  }

  public Regrow shortened(final double share) {
    return advanced((int) Math.round(total * Math.max(0.0, share)));
  }

  public boolean done() {
    return left <= 0;
  }

  public float grown() {
    return 1.0F - (float) left / total;
  }
}
