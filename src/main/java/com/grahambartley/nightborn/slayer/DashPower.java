package com.grahambartley.nightborn.slayer;

import com.grahambartley.nightborn.skill.PowerAim;
import com.grahambartley.nightborn.skill.PowerAttempt;
import com.grahambartley.nightborn.skill.PowerGroup;
import com.grahambartley.nightborn.skill.PowerKind;
import com.grahambartley.nightborn.skill.PowerUse;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;

public record DashPower(
    float distance, int untouchableTicks, int dodgeTicks, int staggerTicks, float threatRange)
    implements PowerKind {

  public static final Codec<DashPower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(1.0F, 8.0F)
                          .fieldOf("distance")
                          .forGetter(DashPower::distance),
                      Codec.intRange(0, 40)
                          .fieldOf("untouchable_ticks")
                          .forGetter(DashPower::untouchableTicks),
                      Codec.intRange(0, 40).fieldOf("dodge_ticks").forGetter(DashPower::dodgeTicks),
                      Codec.intRange(1, 200)
                          .fieldOf("stagger_ticks")
                          .forGetter(DashPower::staggerTicks),
                      Codec.floatRange(1.0F, 16.0F)
                          .fieldOf("threat_range")
                          .forGetter(DashPower::threatRange))
                  .apply(instance, DashPower::new));

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return PowerAim.at(
        Dashes.destination(attempt.caster(), this, attempt.heading(), attempt.cast()),
        PowerUse.Verdict.NOWHERE,
        landing -> Dashes.go(attempt.caster(), landing, this));
  }

  @Override
  public Optional<PowerGroup> group() {
    return Optional.of(PowerGroup.MOVES);
  }
}
