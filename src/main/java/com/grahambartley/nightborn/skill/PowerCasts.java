package com.grahambartley.nightborn.skill;

import com.grahambartley.nightborn.mind.Glamour;
import com.grahambartley.nightborn.village.SuspicionCause;
import com.grahambartley.nightborn.village.VampireSigns;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;

final class PowerCasts {

  private PowerCasts() {}

  static void apply(final PowerAttempt attempt, final PowerAim aim, final boolean showsClip) {
    final LivingEntity caster = attempt.caster();
    final SkillPower power = attempt.power();
    if (!power.has(PowerTrait.KEEPS_A_GLAMOUR)) {
      Glamour.end(caster);
    }
    for (final StatusEffectInstance effect : power.effects()) {
      caster.addStatusEffect(new StatusEffectInstance(effect), caster);
    }
    if (!power.has(PowerTrait.GOES_UNNOTICED)) {
      VampireSigns.shown(caster, SuspicionCause.SEEN_USING_A_POWER);
    }
    aim.cast().run();
    if (showsClip) {
      power.clip().ifPresent(clip -> ClipShow.show(caster, clip));
    }
    power.sound().ifPresent(sound -> sound.play(caster));
  }
}
