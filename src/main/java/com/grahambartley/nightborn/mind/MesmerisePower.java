package com.grahambartley.nightborn.mind;

import com.grahambartley.nightborn.skill.MobPowerUse;
import com.grahambartley.nightborn.skill.PowerAim;
import com.grahambartley.nightborn.skill.PowerAttempt;
import com.grahambartley.nightborn.skill.PowerKind;
import com.grahambartley.nightborn.skill.PowerUse;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;

public record MesmerisePower(
    float range, int stareTicks, int durationTicks, int playerDurationTicks, int playerSlowness)
    implements PowerKind {

  public static final Codec<MesmerisePower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(1.0F, MobPowerUse.MAX_RANGE)
                          .fieldOf("range")
                          .forGetter(MesmerisePower::range),
                      Codec.intRange(1, 200)
                          .fieldOf("stare_ticks")
                          .forGetter(MesmerisePower::stareTicks),
                      Codec.intRange(1, 6000)
                          .fieldOf("duration_ticks")
                          .forGetter(MesmerisePower::durationTicks),
                      Codec.intRange(1, 6000)
                          .fieldOf("player_duration_ticks")
                          .forGetter(MesmerisePower::playerDurationTicks),
                      Codec.intRange(0, 6)
                          .fieldOf("player_slowness")
                          .forGetter(MesmerisePower::playerSlowness))
                  .apply(instance, MesmerisePower::new));

  public int durationFor(final boolean player) {
    return player ? playerDurationTicks : durationTicks;
  }

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return PowerAim.at(
        Optional.ofNullable(Mesmerise.target(attempt.caster(), range, attempt.cast())),
        PowerUse.Verdict.UNSEEN,
        target -> Gazes.start(attempt.caster(), target, this));
  }
}
