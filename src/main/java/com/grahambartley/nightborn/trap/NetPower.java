package com.grahambartley.nightborn.trap;

import com.grahambartley.nightborn.skill.PowerAim;
import com.grahambartley.nightborn.skill.PowerAttempt;
import com.grahambartley.nightborn.skill.PowerKind;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Hand;

public record NetPower(
    float range, float speed, int groundTicks, RegistryKey<DamageType> damageType)
    implements PowerKind {

  public static final Codec<NetPower> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.floatRange(1.0F, 64.0F).fieldOf("range").forGetter(NetPower::range),
                      Codec.floatRange(0.5F, 4.0F).fieldOf("speed").forGetter(NetPower::speed),
                      Codec.intRange(1, 1200)
                          .fieldOf("ground_ticks")
                          .forGetter(NetPower::groundTicks),
                      RegistryKey.createCodec(RegistryKeys.DAMAGE_TYPE)
                          .fieldOf("damage_type")
                          .forGetter(NetPower::damageType))
                  .apply(instance, NetPower::new));

  public int flightTicks() {
    return (int) Math.ceil(range / speed);
  }

  @Override
  public PowerAim aim(final PowerAttempt attempt) {
    return PowerAim.ready(
        () -> {
          Nets.launch(attempt.caster(), attempt.id(), this);
          attempt.caster().swingHand(Hand.MAIN_HAND, true);
        });
  }
}
