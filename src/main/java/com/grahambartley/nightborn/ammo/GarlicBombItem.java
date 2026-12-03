package com.grahambartley.nightborn.ammo;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ProjectileItem;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Position;
import net.minecraft.world.World;

public class GarlicBombItem extends Item implements CrossbowAmmo, ProjectileItem {

  static final float THROW_ROLL = -20.0F;
  static final float THROW_SPEED = 0.5F;
  static final float THROW_DIVERGENCE = 1.0F;
  static final float THROW_VOLUME = 0.5F;
  static final float THROW_PITCH = 0.4F;
  static final float PITCH_BASE = 0.8F;
  static final float PITCH_SPREAD = 0.4F;

  public GarlicBombItem(final Item.Settings settings) {
    super(settings);
  }

  @Override
  public TypedActionResult<ItemStack> use(
      final World world, final PlayerEntity user, final Hand hand) {
    final ItemStack stack = user.getStackInHand(hand);
    world.playSound(
        null,
        user.getX(),
        user.getY(),
        user.getZ(),
        SoundEvents.ENTITY_SPLASH_POTION_THROW,
        SoundCategory.PLAYERS,
        THROW_VOLUME,
        THROW_PITCH / (world.getRandom().nextFloat() * PITCH_SPREAD + PITCH_BASE));
    if (!world.isClient()) {
      final GarlicBombEntity bomb = GarlicBombEntity.from(world, user, stack);
      bomb.setVelocity(
          user, user.getPitch(), user.getYaw(), THROW_ROLL, THROW_SPEED, THROW_DIVERGENCE);
      world.spawnEntity(bomb);
    }
    user.incrementStat(Stats.USED.getOrCreateStat(this));
    stack.decrementUnlessCreative(1, user);
    return TypedActionResult.success(stack, world.isClient());
  }

  @Override
  public ProjectileEntity createProjectile(
      final World world,
      final LivingEntity shooter,
      final ItemStack ammo,
      final ItemStack crossbow,
      final boolean critical) {
    return GarlicBombEntity.from(world, shooter, ammo);
  }

  @Override
  public ProjectileEntity createEntity(
      final World world, final Position pos, final ItemStack stack, final Direction direction) {
    return GarlicBombEntity.at(world, pos, stack);
  }
}
