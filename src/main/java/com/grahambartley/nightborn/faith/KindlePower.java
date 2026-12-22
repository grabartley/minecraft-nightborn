package com.grahambartley.nightborn.faith;

import com.grahambartley.nightborn.skill.PowerAim;
import com.grahambartley.nightborn.skill.PowerAttempt;
import com.grahambartley.nightborn.skill.PowerGroup;
import com.grahambartley.nightborn.skill.PowerKind;
import com.grahambartley.nightborn.skill.PowerUse;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;

public record KindlePower(float cost, int durationTicks, float damage, int burnTicks)
    implements PowerKind {

  public static final Codec<KindlePower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(0.0F, 20.0F)
                          .fieldOf("health_cost")
                          .forGetter(KindlePower::cost),
                      Codec.intRange(20, 72000)
                          .fieldOf("duration_ticks")
                          .forGetter(KindlePower::durationTicks),
                      Codec.floatRange(0.0F, 20.0F)
                          .fieldOf("damage")
                          .forGetter(KindlePower::damage),
                      Codec.intRange(0, 400)
                          .fieldOf("burn_ticks")
                          .forGetter(KindlePower::burnTicks))
                  .apply(instance, KindlePower::new));

  public Flame flame(final long now) {
    return new Flame(now + durationTicks, damage, burnTicks);
  }

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    final LivingEntity caster = attempt.caster();
    if (!Wielders.armed(caster)) {
      return PowerAim.refused(PowerUse.Verdict.NO_WEAPON);
    }
    if (!Kindling.affords(caster, this)) {
      return PowerAim.refused(PowerUse.Verdict.TOO_HURT);
    }
    return PowerAim.ready(
        () -> {
          Kindling.light(caster, this);
          caster.swingHand(Hand.MAIN_HAND, true);
        });
  }

  @Override
  public Optional<PowerGroup> group() {
    return Optional.of(FaithPowers.ONE_ONLY);
  }
}
