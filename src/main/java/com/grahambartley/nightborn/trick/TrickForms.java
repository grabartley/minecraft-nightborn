package com.grahambartley.nightborn.trick;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

public record TrickForms(
    FormStats shortForm,
    FormStats longForm,
    String clips,
    TrickSounds sounds,
    Optional<TrickCast> cast) {

  public static final Codec<TrickForms> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      FormStats.CODEC.fieldOf("short").forGetter(TrickForms::shortForm),
                      FormStats.CODEC.fieldOf("long").forGetter(TrickForms::longForm),
                      Codec.STRING.fieldOf("clips").forGetter(TrickForms::clips),
                      TrickSounds.CODEC.fieldOf("sounds").forGetter(TrickForms::sounds),
                      TrickCast.CODEC.optionalFieldOf("cast").forGetter(TrickForms::cast))
                  .apply(instance, TrickForms::new));

  public static final PacketCodec<ByteBuf, TrickForms> PACKET_CODEC = PacketCodecs.codec(CODEC);

  public TrickForms(
      final FormStats shortForm,
      final FormStats longForm,
      final String clips,
      final TrickSounds sounds) {
    this(shortForm, longForm, clips, sounds, Optional.empty());
  }

  public boolean casts(final TrickForm form) {
    return form == TrickForm.LONG && cast.isPresent();
  }

  public FormStats of(final TrickForm form) {
    return form == TrickForm.LONG ? longForm : shortForm;
  }
}
