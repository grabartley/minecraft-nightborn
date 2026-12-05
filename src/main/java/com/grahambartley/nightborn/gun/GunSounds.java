package com.grahambartley.nightborn.gun;

import net.minecraft.sound.SoundEvent;

public record GunSounds(
    SoundEvent shot,
    SoundEvent prime,
    SoundEvent primeFouled,
    SoundEvent seat,
    SoundEvent seatFouled,
    SoundEvent ram,
    SoundEvent ramFouled,
    SoundEvent powder,
    SoundEvent interrupt) {

  public SoundEvent step(final Reload.Step step, final boolean fouled) {
    return switch (step) {
      case POWDER -> powder;
      case PRIME -> fouled ? primeFouled : prime;
      case SEAT -> fouled ? seatFouled : seat;
      case RAM -> fouled ? ramFouled : ram;
    };
  }
}
