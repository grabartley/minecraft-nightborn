package com.grahambartley.nightborn.trick;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

public record TrickForms(
    FormStats shortForm, FormStats longForm, String clips, TrickSounds sounds) {

  public static final Codec<TrickForms> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      FormStats.CODEC.fieldOf("short").forGetter(TrickForms::shortForm),
                      FormStats.CODEC.fieldOf("long").forGetter(TrickForms::longForm),
                      Codec.STRING.fieldOf("clips").forGetter(TrickForms::clips),
                      TrickSounds.CODEC.fieldOf("sounds").forGetter(TrickForms::sounds))
                  .apply(instance, TrickForms::new));

  public static final PacketCodec<ByteBuf, TrickForms> PACKET_CODEC = PacketCodecs.codec(CODEC);

  public FormStats of(final TrickForm form) {
    return form == TrickForm.LONG ? longForm : shortForm;
  }
}
