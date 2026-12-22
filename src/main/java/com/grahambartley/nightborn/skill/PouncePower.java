package com.grahambartley.nightborn.skill;

import com.grahambartley.nightborn.slayer.Charges;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.Set;

public record PouncePower(float range, int pinTicks, int playerPinTicks) implements PowerKind {

  public static final Codec<PouncePower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(2.0F, 32.0F).fieldOf("range").forGetter(PouncePower::range),
                      Codec.intRange(1, 600).fieldOf("pin_ticks").forGetter(PouncePower::pinTicks),
                      Codec.intRange(1, 600)
                          .fieldOf("player_pin_ticks")
                          .forGetter(PouncePower::playerPinTicks))
                  .apply(instance, PouncePower::new));

  public int pinFor(final boolean player) {
    return player ? playerPinTicks : pinTicks;
  }

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return PowerAim.at(
        Optional.ofNullable(PowerSight.aimed(attempt.caster(), range, attempt.cast())),
        PowerUse.Verdict.UNSEEN,
        target -> {
          Pounces.start(attempt.caster(), target, this);
          Charges.start(attempt.caster());
        });
  }

  @Override
  public Optional<PowerGroup> group() {
    return Optional.of(PowerGroup.MOVES);
  }

  @Override
  public Set<PowerTrait> traits() {
    return Set.of(PowerTrait.LEAVES_THE_GROUND);
  }
}
