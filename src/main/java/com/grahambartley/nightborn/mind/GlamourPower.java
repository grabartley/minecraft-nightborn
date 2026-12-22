package com.grahambartley.nightborn.mind;

import com.grahambartley.nightborn.skill.PowerAim;
import com.grahambartley.nightborn.skill.PowerAttempt;
import com.grahambartley.nightborn.skill.PowerKind;
import com.grahambartley.nightborn.skill.PowerTrait;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;

public record GlamourPower(int durationTicks) implements PowerKind {

  public static final Codec<GlamourPower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.intRange(1, 12000)
                          .fieldOf("duration_ticks")
                          .forGetter(GlamourPower::durationTicks))
                  .apply(instance, GlamourPower::new));

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return PowerAim.ready(() -> Glamour.start(attempt.caster(), this));
  }

  @Override
  public Set<PowerTrait> traits() {
    return Set.of(PowerTrait.GOES_UNNOTICED, PowerTrait.KEEPS_A_GLAMOUR);
  }
}
