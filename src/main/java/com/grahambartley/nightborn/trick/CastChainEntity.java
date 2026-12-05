package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.occult.MistForm;
import java.util.Optional;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class CastChainEntity extends ThrownEntity implements GeoEntity {

  public static final int HAUL_TICKS = 10;

  static final RawAnimation FLY = RawAnimation.begin().thenLoop("fly");
  static final int UNLATCHED = -1;

  private static final TrackedData<ItemStack> WEAPON =
      DataTracker.registerData(CastChainEntity.class, TrackedDataHandlerRegistry.ITEM_STACK);
  private static final TrackedData<Integer> LATCHED =
      DataTracker.registerData(CastChainEntity.class, TrackedDataHandlerRegistry.INTEGER);

  private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
  private ItemStack held = ItemStack.EMPTY;
  @Nullable private TrickForms forms;
  private Vec3d from = Vec3d.ZERO;
  private int latchedAge;
  private boolean resolved;

  public CastChainEntity(final EntityType<? extends CastChainEntity> type, final World world) {
    super(type, world);
  }

  CastChainEntity(
      final World world, final LivingEntity owner, final ItemStack held, final TrickForms forms) {
    super(TrickEntities.CAST_CHAIN, owner, world);
    this.held = held;
    this.forms = forms;
    this.from = getPos();
    getDataTracker().set(WEAPON, held.copyWithCount(1));
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {
    builder.add(WEAPON, ItemStack.EMPTY);
    builder.add(LATCHED, UNLATCHED);
  }

  public ItemStack weapon() {
    return getDataTracker().get(WEAPON);
  }

  public Optional<Entity> latched() {
    final int id = getDataTracker().get(LATCHED);
    return id == UNLATCHED ? Optional.empty() : Optional.ofNullable(getWorld().getEntityById(id));
  }

  @Override
  protected double getGravity() {
    return 0.0;
  }

  @Override
  protected boolean canHit(final Entity entity) {
    return super.canHit(entity) && !MistForm.on(entity);
  }

  @Override
  public void tick() {
    final Optional<Entity> latched = latched();
    if (latched.isPresent()) {
      follow(latched.get());
      return;
    }
    super.tick();
    if (!getWorld().isClient()
        && (forms == null
            || !(getOwner() instanceof LivingEntity thrower)
            || !thrower.isAlive()
            || thrower.getMainHandStack() != held
            || forms.cast().isEmpty()
            || CastRules.spent(getPos().distanceTo(from), forms.cast().get().reach()))) {
      discard();
    }
  }

  private void follow(final Entity target) {
    setVelocity(Vec3d.ZERO);
    setPosition(target.getX(), target.getBodyY(0.5), target.getZ());
    if (!getWorld().isClient() && (++latchedAge >= HAUL_TICKS || !target.isAlive())) {
      discard();
    }
  }

  @Override
  protected void onEntityHit(final EntityHitResult hit) {
    super.onEntityHit(hit);
    if (!(getWorld() instanceof ServerWorld world)) {
      return;
    }
    if (forms != null
        && forms.cast().isPresent()
        && getOwner() instanceof LivingEntity owner
        && hit.getEntity() instanceof LivingEntity target) {
      final CastRules.Hit landed = CastHits.land(world, owner, target, held, forms);
      getDataTracker().set(LATCHED, target.getId());
      resolve(landed == CastRules.Hit.BIND);
    } else {
      playSound(SoundEvents.BLOCK_CHAIN_HIT, 1.0F, 0.8F);
      discard();
    }
  }

  @Override
  protected void onBlockHit(final BlockHitResult hit) {
    super.onBlockHit(hit);
    if (!getWorld().isClient()) {
      playSound(SoundEvents.BLOCK_CHAIN_HIT, 1.0F, 0.8F);
      discard();
    }
  }

  @Override
  public void remove(final RemovalReason reason) {
    if (!getWorld().isClient()) {
      resolve(false);
    }
    super.remove(reason);
  }

  private void resolve(final boolean caught) {
    if (resolved || forms == null) {
      return;
    }
    resolved = true;
    TrickCasts.finish(getOwner() instanceof LivingEntity owner ? owner : null, held, forms, caught);
  }

  @Override
  public boolean shouldSave() {
    return false;
  }

  @Override
  public void registerControllers(final AnimatableManager.ControllerRegistrar controllers) {
    controllers.add(new AnimationController<>(this, "fly", 0, state -> state.setAndContinue(FLY)));
  }

  @Override
  public AnimatableInstanceCache getAnimatableInstanceCache() {
    return cache;
  }
}
