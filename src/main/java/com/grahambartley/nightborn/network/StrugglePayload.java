package com.grahambartley.nightborn.network;

import com.grahambartley.nightborn.Nightborn;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record StrugglePayload() implements CustomPayload {

  public static final StrugglePayload INSTANCE = new StrugglePayload();

  public static final CustomPayload.Id<StrugglePayload> ID =
      new CustomPayload.Id<>(Identifier.of(Nightborn.MOD_ID, "struggle"));

  public static final PacketCodec<ByteBuf, StrugglePayload> CODEC = PacketCodec.unit(INSTANCE);

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
