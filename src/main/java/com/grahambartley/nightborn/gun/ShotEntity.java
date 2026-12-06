package com.grahambartley.nightborn.gun;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ShotEntity extends BallEntity {

  private double blow;

  public ShotEntity(final EntityType<? extends ShotEntity> type, final World world) {
    super(type, world);
  }

  ShotEntity(
      final World world,
      final LivingEntity shooter,
      final ItemStack round,
      final ItemStack gun,
      final Vec3d from,
      final Vec3d heading) {
    super(GunEntities.SHOT, world, shooter, round, gun);
    setPosition(from);
    setVelocity(heading.normalize().multiply(BallFlight.SPEED));
  }

  void strike(final Entity target, final Vec3d at, final double damage) {
    blow = damage;
    onEntityHit(new EntityHitResult(target, at));
  }

  @Override
  protected double blowDamage(final double travelled, final GunProfile gun) {
    return blow;
  }
}
