package com.grahambartley.nightborn.seeker;

import com.grahambartley.nightborn.skill.PowerAim;
import com.grahambartley.nightborn.skill.PowerAttempt;
import com.grahambartley.nightborn.skill.PowerGroup;
import com.grahambartley.nightborn.skill.PowerKind;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

public record RevealPower(
    float range,
    float shareRange,
    int durationTicks,
    int colour,
    List<Identifier> bars,
    List<Veil> lifts)
    implements PowerKind {

  public static final Codec<RevealPower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(1.0F, 128.0F).fieldOf("range").forGetter(RevealPower::range),
                      Codec.floatRange(0.0F, 64.0F)
                          .fieldOf("share_range")
                          .forGetter(RevealPower::shareRange),
                      Codec.intRange(20, 6000)
                          .fieldOf("duration_ticks")
                          .forGetter(RevealPower::durationTicks),
                      Codec.intRange(0, 0xFFFFFF).fieldOf("colour").forGetter(RevealPower::colour),
                      Identifier.CODEC
                          .listOf()
                          .optionalFieldOf("bars", List.of())
                          .forGetter(RevealPower::bars),
                      Veil.CODEC
                          .listOf()
                          .optionalFieldOf("lifts", List.of())
                          .forGetter(RevealPower::lifts))
                  .apply(instance, RevealPower::new));

  public RevealPower {
    bars = List.copyOf(bars);
    lifts = List.copyOf(lifts);
  }

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return PowerAim.ready(
        () -> {
          Revelations.reveal(attempt.caster(), this);
          attempt.caster().swingHand(Hand.MAIN_HAND, true);
        });
  }

  @Override
  public Optional<PowerGroup> group() {
    return Optional.of(SeekerPowers.ONE_ONLY);
  }
}
