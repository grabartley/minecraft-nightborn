package com.grahambartley.nightborn.trick;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Locale;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.function.ValueLists;

public enum TrickForm implements StringIdentifiable {
  SHORT,
  LONG;

  public static final Codec<TrickForm> CODEC = StringIdentifiable.createCodec(TrickForm::values);

  public static final PacketCodec<ByteBuf, TrickForm> PACKET_CODEC =
      PacketCodecs.indexed(
          ValueLists.createIdToValueFunction(
              TrickForm::ordinal, values(), ValueLists.OutOfBoundsHandling.ZERO),
          TrickForm::ordinal);

  public TrickForm other() {
    return this == SHORT ? LONG : SHORT;
  }

  @Override
  public String asString() {
    return name().toLowerCase(Locale.ROOT);
  }
}
