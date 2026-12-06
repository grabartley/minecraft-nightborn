package com.grahambartley.nightborn.gun;

import java.util.Optional;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.FlyingItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class BallEntity extends PersistentProjectileEntity implements FlyingItemEntity {

  static final String ORIGIN_KEY = "Origin";

  private static final TrackedData<ItemStack> SHOWN =
      DataTracker.registerData(BallEntity.class, TrackedDataHandlerRegistry.ITEM_STACK);

  private Vec3d origin = Vec3d.ZERO;

  public BallEntity(final EntityType<? extends BallEntity> type, final World world) {
    super(type, world);
  }

  BallEntity(
      final World world, final LivingEntity shooter, final ItemStack round, final ItemStack gun) {
    this(GunEntities.BALL, world, shooter, round, gun);
  }

  protected BallEntity(
      final EntityType<? extends BallEntity> type,
      final World world,
      final LivingEntity shooter,
      final ItemStack round,
      final ItemStack gun) {
    super(type, shooter, world, round.copyWithCount(1), gun);
    origin = getPos();
    pickupType = PickupPermission.DISALLOWED;
    dataTracker.set(SHOWN, round.copyWithCount(1));
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {
    super.initDataTracker(builder);
    builder.add(SHOWN, ItemStack.EMPTY);
  }

  @Override
  public ItemStack getStack() {
    final ItemStack shown = dataTracker.get(SHOWN);
    return shown.isEmpty() ? new ItemStack(GunItems.IRON_BALL) : shown;
  }

  @Override
  protected ItemStack getDefaultItemStack() {
    return new ItemStack(GunItems.IRON_BALL);
  }

  @Override
  protected double getGravity() {
    return 0.0;
  }

  @Override
  protected SoundEvent getHitSound() {
    return SoundEvents.ENTITY_ARROW_HIT;
  }

  public Optional<GunProfile> profile() {
    final ItemStack weapon = getWeaponStack();
    return weapon == null ? Optional.empty() : GunItem.profile(weapon);
  }

  @Override
  public void tick() {
    super.tick();
    if (!getWorld().isClient()
        && profile()
            .map(gun -> BallFlight.spent(getPos().distanceTo(origin), gun.spentBlocks()))
            .orElse(true)) {
      discard();
    }
  }

  @Override
  protected void onEntityHit(final EntityHitResult hit) {
    final Optional<GunProfile> profile = profile();
    final double travelled = hit.getPos().distanceTo(origin);
    if (profile.isEmpty() || BallFlight.spent(travelled, profile.get().spentBlocks())) {
      discard();
      return;
    }
    setDamage(BallFlight.perSpeed(blowDamage(travelled, profile.get()), getVelocity().length()));
    super.onEntityHit(hit);
    if (!isRemoved() && !getWorld().isClient() && getPierceLevel() <= 0) {
      discard();
    }
  }

  protected double blowDamage(final double travelled, final GunProfile gun) {
    return BallFlight.damage(travelled, gun.damage(), gun.trueBlocks(), gun.spentBlocks());
  }

  @Override
  protected void onBlockHit(final BlockHitResult hit) {
    super.onBlockHit(hit);
    if (getWorld() instanceof ServerWorld world) {
      final Vec3d at = hit.getPos();
      world.spawnParticles(
          new BlockStateParticleEffect(ParticleTypes.BLOCK, world.getBlockState(hit.getBlockPos())),
          at.x,
          at.y,
          at.z,
          6,
          0.05,
          0.05,
          0.05,
          0.1);
      discard();
    }
  }

  @Override
  public void writeCustomDataToNbt(final NbtCompound nbt) {
    super.writeCustomDataToNbt(nbt);
    final NbtCompound at = new NbtCompound();
    at.putDouble("x", origin.x);
    at.putDouble("y", origin.y);
    at.putDouble("z", origin.z);
    nbt.put(ORIGIN_KEY, at);
  }

  @Override
  public void readCustomDataFromNbt(final NbtCompound nbt) {
    super.readCustomDataFromNbt(nbt);
    final NbtCompound at = nbt.getCompound(ORIGIN_KEY);
    origin = new Vec3d(at.getDouble("x"), at.getDouble("y"), at.getDouble("z"));
    dataTracker.set(SHOWN, getItemStack().copyWithCount(1));
  }
}
