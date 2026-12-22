package com.grahambartley.nightborn.mind;

import com.grahambartley.nightborn.mob.brain.GroupViews;
import com.grahambartley.nightborn.skill.MobPowerUse;
import com.grahambartley.nightborn.skill.PowerAim;
import com.grahambartley.nightborn.skill.PowerAttempt;
import com.grahambartley.nightborn.skill.PowerKind;
import com.grahambartley.nightborn.skill.PowerUse;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record CommandPower(float range, int durationTicks) implements PowerKind {

  public static final Codec<CommandPower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(1.0F, MobPowerUse.MAX_RANGE)
                          .fieldOf("range")
                          .forGetter(CommandPower::range),
                      Codec.intRange(1, 6000)
                          .fieldOf("duration_ticks")
                          .forGetter(CommandPower::durationTicks))
                  .apply(instance, CommandPower::new));

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return PowerAim.at(
        Commands.aim(attempt.caster(), this, GroupViews::foes),
        PowerUse.Verdict.NO_SUBJECT,
        order -> Commands.give(attempt.caster(), order, this));
  }
}
