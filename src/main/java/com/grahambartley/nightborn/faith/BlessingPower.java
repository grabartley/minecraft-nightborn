package com.grahambartley.nightborn.faith;

import com.grahambartley.nightborn.occult.Circles;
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

public record BlessingPower(float range, int durationTicks) implements PowerKind {

  public static final Codec<BlessingPower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(1.0F, 16.0F)
                          .fieldOf("range")
                          .forGetter(BlessingPower::range),
                      Codec.intRange(20, 72000)
                          .fieldOf("duration_ticks")
                          .forGetter(BlessingPower::durationTicks))
                  .apply(instance, BlessingPower::new));

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    final LivingEntity caster = attempt.caster();
    final LivingEntity wielder = Wielders.blessed(caster, range, attempt.cast()).orElse(null);
    if (wielder == null) {
      return PowerAim.refused(PowerUse.Verdict.NO_WEAPON);
    }
    if (smothered(caster) || smothered(wielder)) {
      return PowerAim.refused(PowerUse.Verdict.SMOTHERED);
    }
    return PowerAim.ready(
        () -> {
          Blessings.bless(caster, wielder, this);
          caster.swingHand(Hand.MAIN_HAND, true);
        });
  }

  @Override
  public Optional<PowerGroup> group() {
    return Optional.of(FaithPowers.ONE_ONLY);
  }

  private static boolean smothered(final LivingEntity entity) {
    return Circles.stopsPrayers(entity.getWorld(), entity.getPos());
  }
}
