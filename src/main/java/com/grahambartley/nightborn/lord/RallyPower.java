package com.grahambartley.nightborn.lord;

import com.grahambartley.nightborn.skill.PowerAim;
import com.grahambartley.nightborn.skill.PowerAttempt;
import com.grahambartley.nightborn.skill.PowerKind;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record RallyPower(int range) implements PowerKind {

  public static final Codec<RallyPower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(Codec.intRange(1, 48).fieldOf("range").forGetter(RallyPower::range))
                  .apply(instance, RallyPower::new));

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return PowerAim.ready(() -> Rally.call(attempt.caster(), this));
  }
}
