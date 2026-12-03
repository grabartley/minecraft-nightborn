package com.grahambartley.nightborn.client.moment;

import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;

public final class TurningMistParticle extends SpriteBillboardParticle {

  static final int MIN_AGE = 40;
  static final int AGE_SPREAD = 25;
  static final float SIZE = 0.09F;
  static final float SIZE_SPREAD = 0.06F;
  static final float NEAREST = 0.15F;
  static final float FARTHEST = 0.55F;
  static final double RISE = 0.035;
  static final float RED = 0.5F;
  static final float GREEN = 0.03F;
  static final float BLUE = 0.07F;
  static final float DENSEST = 0.55F;

  private final SpriteProvider sprites;
  private final double centreX;
  private final double centreZ;
  private final float startRadius;
  private final float phase;
  private final float fullSize;

  TurningMistParticle(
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
    this.startRadius = MathHelper.lerp(random.nextFloat(), NEAREST, FARTHEST);
    this.phase = random.nextFloat() * MathHelper.TAU;
    this.centreX = x - MistSwirl.offsetX(startRadius, phase);
    this.centreZ = z - MistSwirl.offsetZ(startRadius, phase);
    this.velocityY = RISE + velocityY;
    this.gravityStrength = 0.0F;
    this.velocityMultiplier = 1.0F;
    this.collidesWithWorld = false;
    this.maxAge = MIN_AGE + random.nextInt(AGE_SPREAD);
    this.fullSize = SIZE + random.nextFloat() * SIZE_SPREAD;
    setColor(RED, GREEN, BLUE);
    this.alpha = DENSEST * SparkLife.alpha(0, maxAge);
    setSpriteForAge(sprites);
  }

  @Override
  public void tick() {
    final float next = age + 1.0F;
    final float radius = MistSwirl.radius(startRadius, next, maxAge);
    final float angle = MistSwirl.angle(phase, next);
    velocityX = centreX + MistSwirl.offsetX(radius, angle) - x;
    velocityZ = centreZ + MistSwirl.offsetZ(radius, angle) - z;
    super.tick();
    if (!dead) {
      setSpriteForAge(sprites);
      alpha = DENSEST * SparkLife.alpha(age, maxAge);
    }
  }

  @Override
  public float getSize(final float tickDelta) {
    return fullSize * (2.0F - SparkLife.scale(age + tickDelta, maxAge));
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
