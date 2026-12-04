package com.grahambartley.nightborn.network;

import com.grahambartley.nightborn.Nightborn;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record CloseWheelPayload(int entityId) implements CustomPayload {

  public static final CustomPayload.Id<CloseWheelPayload> ID =
      new CustomPayload.Id<>(Identifier.of(Nightborn.MOD_ID, "close_wheel"));

  public static final PacketCodec<ByteBuf, CloseWheelPayload> CODEC =
      PacketCodec.tuple(PacketCodecs.VAR_INT, CloseWheelPayload::entityId, CloseWheelPayload::new);

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
