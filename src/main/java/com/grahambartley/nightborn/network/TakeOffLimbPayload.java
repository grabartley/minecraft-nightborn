package com.grahambartley.nightborn.network;

import com.grahambartley.nightborn.Nightborn;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record TakeOffLimbPayload() implements CustomPayload {

  public static final TakeOffLimbPayload INSTANCE = new TakeOffLimbPayload();

  public static final CustomPayload.Id<TakeOffLimbPayload> ID =
      new CustomPayload.Id<>(Identifier.of(Nightborn.MOD_ID, "take_off_limb"));

  public static final PacketCodec<ByteBuf, TakeOffLimbPayload> CODEC = PacketCodec.unit(INSTANCE);

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
