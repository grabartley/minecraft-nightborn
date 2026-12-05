package com.grahambartley.nightborn.network;

import com.grahambartley.nightborn.Nightborn;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ChangeFormPayload() implements CustomPayload {

  public static final ChangeFormPayload INSTANCE = new ChangeFormPayload();

  public static final CustomPayload.Id<ChangeFormPayload> ID =
      new CustomPayload.Id<>(Identifier.of(Nightborn.MOD_ID, "change_form"));

  public static final PacketCodec<ByteBuf, ChangeFormPayload> CODEC = PacketCodec.unit(INSTANCE);

  @Override
  public Id<? extends CustomPayload> getId() {
    return ID;
  }
}
