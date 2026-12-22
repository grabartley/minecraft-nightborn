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

public record SightPower(
    float range, int durationTicks, int colour, List<Veil> seesThrough, List<Identifier> bars)
    implements PowerKind {

  public static final Codec<SightPower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(1.0F, 128.0F).fieldOf("range").forGetter(SightPower::range),
                      Codec.intRange(20, 6000)
                          .fieldOf("duration_ticks")
                          .forGetter(SightPower::durationTicks),
                      Codec.intRange(0, 0xFFFFFF).fieldOf("colour").forGetter(SightPower::colour),
                      Veil.CODEC
                          .listOf()
                          .optionalFieldOf("sees_through", List.of())
                          .forGetter(SightPower::seesThrough),
                      Identifier.CODEC
                          .listOf()
                          .optionalFieldOf("bars", List.of())
                          .forGetter(SightPower::bars))
                  .apply(instance, SightPower::new));

  public SightPower {
    seesThrough = List.copyOf(seesThrough);
    bars = List.copyOf(bars);
  }

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return PowerAim.ready(
        () -> {
          TrueSights.see(attempt.caster(), this);
          attempt.caster().swingHand(Hand.MAIN_HAND, true);
        });
  }

  @Override
  public Optional<PowerGroup> group() {
    return Optional.of(SeekerPowers.ONE_ONLY);
  }
}
