package com.grahambartley.nightborn.network;

import com.grahambartley.nightborn.Nightborn;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record FireOffHandPayload() implements CustomPayload {

  public static final FireOffHandPayload INSTANCE = new FireOffHandPayload();

  public static final CustomPayload.Id<FireOffHandPayload> ID =
      new CustomPayload.Id<>(Identifier.of(Nightborn.MOD_ID, "fire_off_hand"));

  public static final PacketCodec<ByteBuf, FireOffHandPayload> CODEC = PacketCodec.unit(INSTANCE);

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
