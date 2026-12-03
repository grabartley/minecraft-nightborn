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
        0.5F,
        0.4F / (world.getRandom().nextFloat() * 0.4F + 0.8F));
    if (!world.isClient()) {
      final GarlicBombEntity bomb = new GarlicBombEntity(world, user);
      bomb.setItem(stack.copyWithCount(1));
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
    final GarlicBombEntity bomb = new GarlicBombEntity(world, shooter);
    bomb.setItem(ammo.copyWithCount(1));
    return bomb;
  }

  @Override
  public ProjectileEntity createEntity(
      final World world, final Position pos, final ItemStack stack, final Direction direction) {
    final GarlicBombEntity bomb = new GarlicBombEntity(world, pos.getX(), pos.getY(), pos.getZ());
    bomb.setItem(stack.copyWithCount(1));
    return bomb;
  }
}
