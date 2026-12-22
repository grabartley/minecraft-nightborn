package com.grahambartley.nightborn.sight;

import com.grahambartley.nightborn.skill.MobPowerUse;
import com.grahambartley.nightborn.skill.PowerAim;
import com.grahambartley.nightborn.skill.PowerAttempt;
import com.grahambartley.nightborn.skill.PowerKind;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record SensePower(float range, int durationTicks) implements PowerKind {

  public static final Codec<SensePower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(1.0F, MobPowerUse.MAX_RANGE)
                          .fieldOf("range")
                          .forGetter(SensePower::range),
                      Codec.intRange(1, 6000)
                          .fieldOf("duration_ticks")
                          .forGetter(SensePower::durationTicks))
                  .apply(instance, SensePower::new));

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return PowerAim.ready(
        () -> Sights.give(attempt.caster(), Sight.sense(range, attempt.now() + durationTicks)));
  }
}
