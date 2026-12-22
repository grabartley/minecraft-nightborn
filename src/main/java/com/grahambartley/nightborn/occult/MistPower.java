package com.grahambartley.nightborn.occult;

import com.grahambartley.nightborn.skill.PowerAim;
import com.grahambartley.nightborn.skill.PowerAttempt;
import com.grahambartley.nightborn.skill.PowerGroup;
import com.grahambartley.nightborn.skill.PowerKind;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;

public record MistPower(int durationTicks, float harm) implements PowerKind {

  public static final Codec<MistPower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.intRange(1, 6000)
                          .fieldOf("duration_ticks")
                          .forGetter(MistPower::durationTicks),
                      Codec.floatRange(1.0F, 10.0F).fieldOf("harm").forGetter(MistPower::harm))
                  .apply(instance, MistPower::new));

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return PowerAim.ready(() -> MistForm.enter(attempt.caster(), this));
  }

  @Override
  public Optional<PowerGroup> group() {
    return Optional.of(PowerGroup.MOVES);
  }
}
