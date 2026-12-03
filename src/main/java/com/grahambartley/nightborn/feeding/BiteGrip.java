package com.grahambartley.nightborn.feeding;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

public record BiteGrip(int biter, int struggle, boolean struggles) {

  public static final PacketCodec<ByteBuf, BiteGrip> PACKET_CODEC =
      PacketCodec.tuple(
          PacketCodecs.VAR_INT,
          BiteGrip::biter,
          PacketCodecs.VAR_INT,
          BiteGrip::struggle,
          PacketCodecs.BOOL,
          BiteGrip::struggles,
          BiteGrip::new);

  public float share() {
    return Math.max(0, Math.min(100, struggle)) / 100.0F;
  }
}
