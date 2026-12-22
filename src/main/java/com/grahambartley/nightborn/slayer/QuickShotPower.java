package com.grahambartley.nightborn.slayer;

import com.grahambartley.nightborn.skill.PowerAim;
import com.grahambartley.nightborn.skill.PowerAttempt;
import com.grahambartley.nightborn.skill.PowerGroup;
import com.grahambartley.nightborn.skill.PowerKind;
import com.grahambartley.nightborn.skill.PowerUse;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;

public record QuickShotPower(float speed, float divergence) implements PowerKind {

  public static final Codec<QuickShotPower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(0.5F, 6.0F)
                          .fieldOf("speed")
                          .forGetter(QuickShotPower::speed),
                      Codec.floatRange(0.0F, 10.0F)
                          .fieldOf("divergence")
                          .forGetter(QuickShotPower::divergence))
                  .apply(instance, QuickShotPower::new));

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return QuickShots.loaded(attempt.caster()).isPresent()
        ? PowerAim.ready(() -> QuickShots.fire(attempt.caster(), this))
        : PowerAim.refused(PowerUse.Verdict.UNLOADED);
  }

  @Override
  public Optional<PowerGroup> group() {
    return Optional.of(SlayerPowers.ONE_ONLY);
  }
}
