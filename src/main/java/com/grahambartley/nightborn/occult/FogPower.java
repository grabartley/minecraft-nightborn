package com.grahambartley.nightborn.occult;

import com.grahambartley.nightborn.skill.PowerAim;
import com.grahambartley.nightborn.skill.PowerAttempt;
import com.grahambartley.nightborn.skill.PowerKind;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.Identifier;

public record FogPower(
    float radius,
    int durationTicks,
    List<StatusEffectInstance> effects,
    Optional<Identifier> look,
    float rise)
    implements PowerKind {

  public static final Codec<FogPower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(1.0F, 16.0F).fieldOf("radius").forGetter(FogPower::radius),
                      Codec.intRange(20, 1200)
                          .fieldOf("duration_ticks")
                          .forGetter(FogPower::durationTicks),
                      StatusEffectInstance.CODEC
                          .listOf()
                          .fieldOf("effects")
                          .forGetter(FogPower::effects),
                      Identifier.CODEC.optionalFieldOf("look").forGetter(FogPower::look),
                      Codec.floatRange(0.0F, 16.0F)
                          .optionalFieldOf("rise", 0.0F)
                          .forGetter(FogPower::rise))
                  .apply(instance, FogPower::new));

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return PowerAim.ready(() -> FogClouds.spawn(attempt.caster(), this));
  }
}
