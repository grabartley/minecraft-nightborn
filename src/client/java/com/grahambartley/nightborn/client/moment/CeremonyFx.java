package com.grahambartley.nightborn.client.moment;

import com.grahambartley.nightborn.moment.MomentEffects;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.particle.SimpleParticleType;

public final class CeremonyFx {

  private CeremonyFx() {}

  public static void register() {
    ParticleFactoryRegistry.getInstance()
        .register(
            MomentEffects.OATH_SPARK,
            sprites ->
                (ParticleFactory<SimpleParticleType>)
                    (type, world, x, y, z, velocityX, velocityY, velocityZ) ->
                        new OathSparkParticle(
                            world, x, y, z, velocityX, velocityY, velocityZ, sprites));
    ParticleFactoryRegistry.getInstance()
        .register(
            MomentEffects.TURNING_MIST,
            sprites ->
                (ParticleFactory<SimpleParticleType>)
                    (type, world, x, y, z, velocityX, velocityY, velocityZ) ->
                        new TurningMistParticle(
                            world, x, y, z, velocityX, velocityY, velocityZ, sprites));
    ParticleFactoryRegistry.getInstance()
        .register(
            MomentEffects.TURNING_BAT,
            sprites ->
                (ParticleFactory<SimpleParticleType>)
                    (type, world, x, y, z, velocityX, velocityY, velocityZ) ->
                        new TurningBatParticle(
                            world, x, y, z, velocityX, velocityY, velocityZ, sprites));
  }
}
