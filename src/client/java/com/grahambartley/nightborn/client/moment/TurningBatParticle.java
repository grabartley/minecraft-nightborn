package com.grahambartley.nightborn.client.moment;

import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;

public final class TurningBatParticle extends SpriteBillboardParticle {

  static final int MIN_AGE = 30;
  static final int AGE_SPREAD = 20;
  static final float SIZE = 0.2F;
  static final float SIZE_SPREAD = 0.08F;
  static final float DRAG = 0.97F;
  static final double LIFT = 0.06;
  static final int LAST_FRAME = BatFlap.BEAT.length - 2;

  private final SpriteProvider sprites;
  private final int flapOffset;

  TurningBatParticle(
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
    this.velocityY = velocityY + LIFT;
    this.velocityZ = velocityZ;
    this.gravityStrength = 0.0F;
    this.velocityMultiplier = DRAG;
    this.collidesWithWorld = false;
    this.maxAge = MIN_AGE + random.nextInt(AGE_SPREAD);
    this.scale = SIZE + random.nextFloat() * SIZE_SPREAD;
    this.flapOffset = random.nextInt(BatFlap.TICKS_PER_FRAME * BatFlap.BEAT.length);
    this.alpha = SparkLife.alpha(0, maxAge);
    showFrame();
  }

  @Override
  public void tick() {
    super.tick();
    if (!dead) {
      showFrame();
      alpha = SparkLife.alpha(age, maxAge);
    }
  }

  private void showFrame() {
    setSprite(sprites.getSprite(BatFlap.frame(age, flapOffset), LAST_FRAME));
  }

  @Override
  public ParticleTextureSheet getType() {
    return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
  }
}
