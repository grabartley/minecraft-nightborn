package com.grahambartley.nightborn.network;

import com.grahambartley.nightborn.Nightborn;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record CenserSwingPayload() implements CustomPayload {

  public static final CenserSwingPayload INSTANCE = new CenserSwingPayload();

  public static final CustomPayload.Id<CenserSwingPayload> ID =
      new CustomPayload.Id<>(Identifier.of(Nightborn.MOD_ID, "censer_swing"));

  public static final PacketCodec<ByteBuf, CenserSwingPayload> CODEC = PacketCodec.unit(INSTANCE);

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
