package com.grahambartley.nightborn.batform;

import com.grahambartley.nightborn.skill.MobPowerUse;
import com.grahambartley.nightborn.skill.PowerAim;
import com.grahambartley.nightborn.skill.PowerAttempt;
import com.grahambartley.nightborn.skill.PowerGroup;
import com.grahambartley.nightborn.skill.PowerKind;
import com.grahambartley.nightborn.skill.PowerTrait;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public record BatFormPower(float landRange, List<String> forcedBy) implements PowerKind {

  public static final Codec<BatFormPower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(1.0F, MobPowerUse.MAX_RANGE)
                          .fieldOf("land_range")
                          .forGetter(BatFormPower::landRange),
                      Codec.STRING
                          .listOf()
                          .optionalFieldOf("forced_by", List.of())
                          .forGetter(BatFormPower::forcedBy))
                  .apply(instance, BatFormPower::new));

  public static boolean chases(
      final Optional<BatFormPower> form, final boolean targetAlive, final double distance) {
    return targetAlive && form.map(power -> !power.landsAt(distance)).orElse(false);
  }

  public boolean landsAt(final double distance) {
    return distance <= landRange;
  }

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return PowerAim.ready(() -> BatForm.enter(attempt.caster()));
  }

  @Override
  public Optional<PowerGroup> group() {
    return Optional.of(PowerGroup.MOVES);
  }

  @Override
  public Set<PowerTrait> traits() {
    return Set.of(
        PowerTrait.LEAVES_THE_GROUND, PowerTrait.CHANGES_SHAPE, PowerTrait.GOES_UNNOTICED);
  }
}
