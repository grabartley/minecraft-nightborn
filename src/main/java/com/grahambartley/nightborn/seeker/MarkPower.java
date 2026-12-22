package com.grahambartley.nightborn.seeker;

import com.grahambartley.nightborn.skill.MobPowerUse;
import com.grahambartley.nightborn.skill.PowerAim;
import com.grahambartley.nightborn.skill.PowerAttempt;
import com.grahambartley.nightborn.skill.PowerGroup;
import com.grahambartley.nightborn.skill.PowerKind;
import com.grahambartley.nightborn.skill.PowerSight;
import com.grahambartley.nightborn.skill.PowerUse;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.Hand;

public record MarkPower(
    float range,
    int durationTicks,
    double damageShare,
    int staggerBonusTicks,
    int colour,
    List<Veil> hiddenBy)
    implements PowerKind {

  public static final Codec<MarkPower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(1.0F, MobPowerUse.MAX_RANGE)
                          .fieldOf("range")
                          .forGetter(MarkPower::range),
                      Codec.intRange(20, 6000)
                          .fieldOf("duration_ticks")
                          .forGetter(MarkPower::durationTicks),
                      Codec.doubleRange(0.0, 1.0)
                          .optionalFieldOf("damage_share", 0.0)
                          .forGetter(MarkPower::damageShare),
                      Codec.intRange(0, 200)
                          .optionalFieldOf("stagger_bonus_ticks", 0)
                          .forGetter(MarkPower::staggerBonusTicks),
                      Codec.intRange(0, 0xFFFFFF).fieldOf("colour").forGetter(MarkPower::colour),
                      Veil.CODEC
                          .listOf()
                          .optionalFieldOf("hidden_by", List.of())
                          .forGetter(MarkPower::hiddenBy))
                  .apply(instance, MarkPower::new));

  public MarkPower {
    hiddenBy = List.copyOf(hiddenBy);
  }

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return PowerAim.at(
        Optional.ofNullable(PowerSight.aimed(attempt.caster(), range, attempt.cast())),
        PowerUse.Verdict.UNSEEN,
        target -> {
          Quarries.mark(attempt.caster(), target, this);
          attempt.caster().swingHand(Hand.MAIN_HAND, true);
        });
  }

  @Override
  public Optional<PowerGroup> group() {
    return Optional.of(SeekerPowers.ONE_ONLY);
  }
}
