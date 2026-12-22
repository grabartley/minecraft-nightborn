package com.grahambartley.nightborn.skill;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;

public record PowerAttempt(
    LivingEntity caster, Identifier id, SkillPower power, PowerHeading heading, CastAim cast) {

  public long now() {
    return caster.getWorld().getTime();
  }
}
