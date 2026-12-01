package com.grahambartley.nightborn.client.moment;

import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.world.ClientWorld;

public final class OathSparkParticle extends SpriteBillboardParticle {

  static final int MIN_AGE = 50;
  static final int AGE_SPREAD = 30;
  static final float SIZE = 0.14F;
  static final float DRAG = 0.93F;
  static final float FALL = 0.035F;
  static final double LIFT = 0.16;
  static final double LIFT_SPREAD = 0.1;

  private final SpriteProvider sprites;

  OathSparkParticle(
      final ClientWorld world,
      final double x,
      final double y,
      final double z,
      final double velocityX,
      final double velocityY,
      final double velocityZ,
      final SpriteProvider sprites) {
    super(world, x, y, z);
    this.sprites = sprites;
    this.velocityX = velocityX;
    this.velocityY = velocityY + LIFT + random.nextDouble() * LIFT_SPREAD;
    this.velocityZ = velocityZ;
    this.gravityStrength = FALL;
    this.velocityMultiplier = DRAG;
    this.collidesWithWorld = false;
    this.maxAge = MIN_AGE + random.nextInt(AGE_SPREAD);
    this.alpha = SparkLife.alpha(0, maxAge);
    setSpriteForAge(sprites);
  }

  @Override
  public void tick() {
    super.tick();
    if (!dead) {
      setSpriteForAge(sprites);
      alpha = SparkLife.alpha(age, maxAge);
    }
  }

  @Override
  public float getSize(final float tickDelta) {
    return SIZE * SparkLife.scale(age + tickDelta, maxAge);
  }

  @Override
  protected int getBrightness(final float tickDelta) {
    return LightmapTextureManager.MAX_LIGHT_COORDINATE;
  }

  @Override
  public ParticleTextureSheet getType() {
    return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
  }
}
