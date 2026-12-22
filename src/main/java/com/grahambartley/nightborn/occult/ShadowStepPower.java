package com.grahambartley.nightborn.occult;

import com.grahambartley.nightborn.skill.PowerAim;
import com.grahambartley.nightborn.skill.PowerAttempt;
import com.grahambartley.nightborn.skill.PowerGroup;
import com.grahambartley.nightborn.skill.PowerKind;
import com.grahambartley.nightborn.skill.PowerUse;
import com.grahambartley.nightborn.slayer.Charges;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;

public record ShadowStepPower(float range, float behind) implements PowerKind {

  public static final Codec<ShadowStepPower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(2.0F, 32.0F)
                          .fieldOf("range")
                          .forGetter(ShadowStepPower::range),
                      Codec.floatRange(0.0F, 4.0F)
                          .fieldOf("behind")
                          .forGetter(ShadowStepPower::behind))
                  .apply(instance, ShadowStepPower::new));

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return PowerAim.at(
        ShadowStep.destination(attempt.caster(), this, attempt.cast()),
        PowerUse.Verdict.NOWHERE,
        landing -> {
          Charges.start(attempt.caster());
          ShadowStep.step(attempt.caster(), landing);
        });
  }

  @Override
  public Optional<PowerGroup> group() {
    return Optional.of(PowerGroup.MOVES);
  }
}
