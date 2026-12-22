package com.grahambartley.nightborn.skill;

import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.LivingEntity;

public interface PowerKind {

  PowerAim aim(PowerAttempt attempt);

  default Optional<PowerGroup> group() {
    return Optional.empty();
  }

  default Set<PowerTrait> traits() {
    return Set.of();
  }

  default Optional<PowerUse.Verdict> recast(final LivingEntity caster) {
    return Optional.empty();
  }

  default double bloodGift(final LivingEntity caster) {
    return 0.0;
  }

  default double cooldownGift(final LivingEntity caster) {
    return 1.0;
  }
}
