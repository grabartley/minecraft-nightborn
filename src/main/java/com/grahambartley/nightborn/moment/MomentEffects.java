package com.grahambartley.nightborn.moment;

import com.grahambartley.nightborn.particle.ModParticles;
import com.grahambartley.nightborn.sound.NightbornSounds;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.sound.SoundEvent;

public final class MomentEffects {

  public static final SimpleParticleType OATH_SPARK = ModParticles.simple("oath_spark");
  public static final SoundEvent OATH_MUSIC = NightbornSounds.register("event.oath.music");
  public static final SoundEvent OATH_CHOIR = NightbornSounds.register("event.oath.choir");
  public static final SimpleParticleType TURNING_MIST = ModParticles.simple("turning_mist");
  public static final SimpleParticleType TURNING_BAT = ModParticles.simple("turning_bat");
  public static final SoundEvent TURNING_ORGAN = NightbornSounds.register("event.turning.organ");

  private MomentEffects() {}

  public static void register() {}
}
