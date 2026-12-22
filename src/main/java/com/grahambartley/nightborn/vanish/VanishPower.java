package com.grahambartley.nightborn.vanish;

import com.grahambartley.nightborn.skill.PowerAim;
import com.grahambartley.nightborn.skill.PowerAttempt;
import com.grahambartley.nightborn.skill.PowerGroup;
import com.grahambartley.nightborn.skill.PowerKind;
import com.grahambartley.nightborn.skill.PowerUse;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;

public record VanishPower(float distance, int goneTicks) implements PowerKind {

  public static final Codec<VanishPower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(2.0F, 8.0F)
                          .fieldOf("distance")
                          .forGetter(VanishPower::distance),
                      Codec.intRange(1, 20).fieldOf("gone_ticks").forGetter(VanishPower::goneTicks))
                  .apply(instance, VanishPower::new));

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return PowerAim.at(
        Vanish.destination(attempt.caster(), this, attempt.heading(), attempt.cast()),
        PowerUse.Verdict.NOWHERE,
        landing -> Vanish.go(attempt.caster(), landing, this));
  }

  @Override
  public Optional<PowerGroup> group() {
    return Optional.of(PowerGroup.MOVES);
  }
}
