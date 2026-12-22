package com.grahambartley.nightborn.faith;

import com.grahambartley.nightborn.skill.PowerAim;
import com.grahambartley.nightborn.skill.PowerAttempt;
import com.grahambartley.nightborn.skill.PowerGroup;
import com.grahambartley.nightborn.skill.PowerKind;
import com.grahambartley.nightborn.skill.PowerUse;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.util.Hand;

public record RebukePower(float range, float arcDegrees, float push, int silenceTicks)
    implements PowerKind {

  public static final Codec<RebukePower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(1.0F, 16.0F).fieldOf("range").forGetter(RebukePower::range),
                      Codec.floatRange(10.0F, 360.0F)
                          .fieldOf("arc_degrees")
                          .forGetter(RebukePower::arcDegrees),
                      Codec.floatRange(0.0F, 5.0F).fieldOf("push").forGetter(RebukePower::push),
                      Codec.intRange(0, 400)
                          .fieldOf("silence_ticks")
                          .forGetter(RebukePower::silenceTicks))
                  .apply(instance, RebukePower::new));

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return Rebukes.armed(attempt.caster())
        ? PowerAim.ready(
            () -> {
              Rebukes.rebuke(attempt.caster(), this);
              attempt.caster().swingHand(Hand.MAIN_HAND, true);
            })
        : PowerAim.refused(PowerUse.Verdict.NO_CRUCIFIX);
  }

  @Override
  public Optional<PowerGroup> group() {
    return Optional.of(FaithPowers.ONE_ONLY);
  }
}
