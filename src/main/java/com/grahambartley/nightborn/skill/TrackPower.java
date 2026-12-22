package com.grahambartley.nightborn.skill;

import com.grahambartley.nightborn.accessory.GiftAttributes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public record TrackPower(int range, int durationTicks) implements PowerKind {

  public static final Codec<TrackPower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.intRange(1, 256).fieldOf("range").forGetter(TrackPower::range),
                      Codec.intRange(1, 6000)
                          .fieldOf("duration_ticks")
                          .forGetter(TrackPower::durationTicks))
                  .apply(instance, TrackPower::new));

  @Override
  public double cooldownGift(final LivingEntity caster) {
    return GiftAttributes.value(caster, GiftAttributes.TRACKING_COOLDOWN);
  }

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return PowerAim.ready(
        () -> {
          if (attempt.caster() instanceof ServerPlayerEntity player) {
            Tracking.start(player, this);
          }
        });
  }
}
