package com.grahambartley.nightborn.network;

import com.grahambartley.nightborn.Nightborn;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record CastPayload() implements CustomPayload {

  public static final CastPayload INSTANCE = new CastPayload();

  public static final CustomPayload.Id<CastPayload> ID =
      new CustomPayload.Id<>(Identifier.of(Nightborn.MOD_ID, "cast"));

  public static final PacketCodec<ByteBuf, CastPayload> CODEC = PacketCodec.unit(INSTANCE);

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
