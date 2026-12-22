package com.grahambartley.nightborn.slayer;

import com.grahambartley.nightborn.skill.PowerAim;
import com.grahambartley.nightborn.skill.PowerAttempt;
import com.grahambartley.nightborn.skill.PowerGroup;
import com.grahambartley.nightborn.skill.PowerKind;
import com.grahambartley.nightborn.skill.PowerSight;
import com.grahambartley.nightborn.skill.PowerUse;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;

public record LungePower(float distance, float gap, float stakeShare, DownBlow downs)
    implements PowerKind {

  public static final Codec<LungePower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(1.0F, 16.0F)
                          .fieldOf("distance")
                          .forGetter(LungePower::distance),
                      Codec.floatRange(0.0F, 2.0F).fieldOf("gap").forGetter(LungePower::gap),
                      Codec.floatRange(0.0F, 4.0F)
                          .fieldOf("stake_share")
                          .forGetter(LungePower::stakeShare),
                      DownBlow.CODEC.fieldOf("downs").forGetter(LungePower::downs))
                  .apply(instance, LungePower::new));

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    final LivingEntity caster = attempt.caster();
    if (!Lunges.armed(caster)) {
      return PowerAim.refused(PowerUse.Verdict.NO_STAKE);
    }
    final LivingEntity target = PowerSight.aimed(caster, distance, attempt.cast());
    if (target == null) {
      return PowerAim.refused(PowerUse.Verdict.UNSEEN);
    }
    return PowerAim.at(
        Lunges.destination(caster, target, this),
        PowerUse.Verdict.NOWHERE,
        landing -> Lunges.strike(caster, target, landing, this));
  }

  @Override
  public Optional<PowerGroup> group() {
    return Optional.of(PowerGroup.MOVES);
  }
}
