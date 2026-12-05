package com.grahambartley.nightborn.trick;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public record TrickCast(
    int windupTicks,
    int cooldownTicks,
    double reach,
    double speed,
    int holdTicks,
    Identifier windupSound,
    Identifier releaseSound,
    Identifier biteSound,
    Identifier dragSound) {

  public static final int MOST_TICKS = 72000;
  public static final double MOST_REACH = 32.0;
  public static final double MOST_SPEED = 4.0;

  public static final Codec<TrickCast> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.intRange(1, MOST_TICKS)
                          .fieldOf("windup_ticks")
                          .forGetter(TrickCast::windupTicks),
                      Codec.intRange(0, MOST_TICKS)
                          .fieldOf("cooldown_ticks")
                          .forGetter(TrickCast::cooldownTicks),
                      Codec.doubleRange(1.0, MOST_REACH)
                          .fieldOf("reach")
                          .forGetter(TrickCast::reach),
                      Codec.doubleRange(0.1, MOST_SPEED)
                          .fieldOf("speed")
                          .forGetter(TrickCast::speed),
                      Codec.intRange(0, MOST_TICKS)
                          .fieldOf("hold_ticks")
                          .forGetter(TrickCast::holdTicks),
                      Identifier.CODEC.fieldOf("windup_sound").forGetter(TrickCast::windupSound),
                      Identifier.CODEC.fieldOf("release_sound").forGetter(TrickCast::releaseSound),
                      Identifier.CODEC.fieldOf("bite_sound").forGetter(TrickCast::biteSound),
                      Identifier.CODEC.fieldOf("drag_sound").forGetter(TrickCast::dragSound))
                  .apply(instance, TrickCast::new));

  public static final PacketCodec<ByteBuf, TrickCast> PACKET_CODEC = PacketCodecs.codec(CODEC);

  public Optional<SoundEvent> windup() {
    return TrickSounds.sound(windupSound);
  }

  public Optional<SoundEvent> release() {
    return TrickSounds.sound(releaseSound);
  }

  public Optional<SoundEvent> bite() {
    return TrickSounds.sound(biteSound);
  }

  public Optional<SoundEvent> drag() {
    return TrickSounds.sound(dragSound);
  }
}
