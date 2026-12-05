package com.grahambartley.nightborn.trick;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public record TrickSounds(Identifier open, Identifier close, Optional<Identifier> hit) {

  public static final Codec<TrickSounds> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Identifier.CODEC.fieldOf("open").forGetter(TrickSounds::open),
                      Identifier.CODEC.fieldOf("close").forGetter(TrickSounds::close),
                      Identifier.CODEC.optionalFieldOf("hit").forGetter(TrickSounds::hit))
                  .apply(instance, TrickSounds::new));

  public Optional<SoundEvent> change(final TrickForm to) {
    return sound(to == TrickForm.LONG ? open : close);
  }

  public Optional<SoundEvent> hitSound() {
    return hit.flatMap(TrickSounds::sound);
  }

  static Optional<SoundEvent> sound(final Identifier id) {
    return Registries.SOUND_EVENT.getOrEmpty(id);
  }
}
