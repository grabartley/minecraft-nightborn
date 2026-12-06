package com.grahambartley.nightborn.trick;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public record TrickBrace(
    double speed,
    double jump,
    float arc,
    double reach,
    int chargeTicks,
    float damage,
    int staggerTicks,
    int restTicks,
    Identifier stopSound) {

  public static final int MOST_TICKS = 1200;
  public static final double MOST_REACH = 8.0;

  public static final Codec<TrickBrace> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.doubleRange(0.0, 1.0)
                          .fieldOf("brace_speed")
                          .forGetter(TrickBrace::speed),
                      Codec.doubleRange(0.0, 1.0).fieldOf("brace_jump").forGetter(TrickBrace::jump),
                      Codec.floatRange(1.0F, 360.0F)
                          .fieldOf("brace_arc")
                          .forGetter(TrickBrace::arc),
                      Codec.doubleRange(0.5, MOST_REACH)
                          .fieldOf("brace_reach")
                          .forGetter(TrickBrace::reach),
                      Codec.intRange(1, MOST_TICKS)
                          .fieldOf("brace_charge_ticks")
                          .forGetter(TrickBrace::chargeTicks),
                      Codec.floatRange(0.0F, FormStats.MOST_DAMAGE)
                          .fieldOf("brace_damage")
                          .forGetter(TrickBrace::damage),
                      Codec.intRange(0, MOST_TICKS)
                          .fieldOf("brace_stagger_ticks")
                          .forGetter(TrickBrace::staggerTicks),
                      Codec.intRange(0, MOST_TICKS)
                          .fieldOf("brace_rest_ticks")
                          .forGetter(TrickBrace::restTicks),
                      Identifier.CODEC.fieldOf("brace_sound").forGetter(TrickBrace::stopSound))
                  .apply(instance, TrickBrace::new));

  public static final PacketCodec<ByteBuf, TrickBrace> PACKET_CODEC = PacketCodecs.codec(CODEC);

  public double speedModifier() {
    return speed - 1.0;
  }

  public double jumpModifier() {
    return jump - 1.0;
  }

  public Optional<SoundEvent> stop() {
    return TrickSounds.sound(stopSound);
  }
}
