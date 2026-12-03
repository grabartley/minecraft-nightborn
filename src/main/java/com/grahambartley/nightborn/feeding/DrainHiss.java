package com.grahambartley.nightborn.feeding;

import com.grahambartley.nightborn.mob.MobSounds;
import com.grahambartley.nightborn.mob.look.VampireRig;
import com.grahambartley.nightborn.mob.look.VampireVoice;
import net.minecraft.sound.SoundEvent;

public final class DrainHiss {

  private DrainHiss() {}

  public static SoundEvent of(final boolean slim) {
    return MobSounds.vampire(slim ? VampireRig.FEMALE : VampireRig.MALE, VampireVoice.HISS);
  }
}
