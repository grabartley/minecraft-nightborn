package com.grahambartley.nightborn.censer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

public record Incense(int left, int full) {

  public static final Incense NONE = new Incense(0, 0);
  public static final int MARKS = 5;

  public static final Codec<Incense> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.intRange(0, Integer.MAX_VALUE).fieldOf("left").forGetter(Incense::left),
                      Codec.intRange(0, Integer.MAX_VALUE).fieldOf("full").forGetter(Incense::full))
                  .apply(instance, Incense::new));

  public static final PacketCodec<ByteBuf, Incense> PACKET_CODEC =
      PacketCodec.tuple(
          PacketCodecs.VAR_INT, Incense::left, PacketCodecs.VAR_INT, Incense::full, Incense::new);

  public Incense {
    full = Math.max(0, full);
    left = Math.clamp(left, 0, full);
  }

  public static Incense full(final int swings) {
    return new Incense(swings, swings);
  }

  public boolean burning() {
    return left > 0;
  }

  public boolean takesCharcoal() {
    return left == 0;
  }

  public Incense burn() {
    return new Incense(left - 1, full);
  }

  public int marks() {
    if (left <= 0 || full <= 0) {
      return 0;
    }
    return Math.min(MARKS, (int) Math.ceil(MARKS * left / (double) full));
  }
}
