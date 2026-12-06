package com.grahambartley.nightborn.censer;

import com.grahambartley.nightborn.gear.SmokeRule;
import com.grahambartley.nightborn.sound.NightbornSounds;
import com.grahambartley.nightborn.vampire.Vampires;
import com.grahambartley.nightborn.weakened.Weakened;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class CenserSmokeEntity extends Entity implements GeoEntity {

  public static final String WEAKENED_SOURCE = "censer_smoke";

  static final RawAnimation DRIFT = RawAnimation.begin().thenLoop("drift");
  static final int WISP_EVERY = 4;

  private static final TrackedData<Float> RADIUS =
      DataTracker.registerData(CenserSmokeEntity.class, TrackedDataHandlerRegistry.FLOAT);
  private static final TrackedData<Integer> FORM_TICKS =
      DataTracker.registerData(CenserSmokeEntity.class, TrackedDataHandlerRegistry.INTEGER);
  private static final TrackedData<Integer> SMOKE_TICKS =
      DataTracker.registerData(CenserSmokeEntity.class, TrackedDataHandlerRegistry.INTEGER);

  private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
  private Optional<UUID> owner = Optional.empty();
  private int strength;
  private int lingerTicks;

  public CenserSmokeEntity(final EntityType<? extends CenserSmokeEntity> type, final World world) {
    super(type, world);
    this.noClip = true;
  }

  CenserSmokeEntity(
      final World world, final LivingEntity owner, final SmokeRule rule, final int formTicks) {
    this(CenserEntities.CENSER_SMOKE, world);
    this.owner = Optional.of(owner.getUuid());
    this.strength = rule.strength();
    this.lingerTicks = rule.lingerTicks();
    getDataTracker().set(RADIUS, (float) rule.radius());
    getDataTracker().set(FORM_TICKS, formTicks);
    getDataTracker().set(SMOKE_TICKS, rule.ticks());
    calculateDimensions();
  }

  @Override
  public void onTrackedDataSet(final TrackedData<?> data) {
    super.onTrackedDataSet(data);
    if (RADIUS.equals(data)) {
      calculateDimensions();
    }
  }

  @Override
  public EntityDimensions getDimensions(final EntityPose pose) {
    return EntityDimensions.changing(radius() * 2.0F, radius() * 2.0F);
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {
    builder.add(RADIUS, 1.25F);
    builder.add(FORM_TICKS, 0);
    builder.add(SMOKE_TICKS, 1);
  }

  public float radius() {
    return getDataTracker().get(RADIUS);
  }

  public int formTicks() {
    return getDataTracker().get(FORM_TICKS);
  }

  public int smokeTicks() {
    return getDataTracker().get(SMOKE_TICKS);
  }

  public boolean ownedBy(final LivingEntity holder) {
    return owner.filter(holder.getUuid()::equals).isPresent();
  }

  public boolean active() {
    return SmokeCloud.active(age, formTicks(), smokeTicks());
  }

  @Override
  public void tick() {
    super.tick();
    if (!(getWorld() instanceof ServerWorld world)) {
      return;
    }
    if (SmokeCloud.spent(age, formTicks(), smokeTicks())) {
      discard();
      return;
    }
    if (!active()) {
      return;
    }
    if (age == formTicks()) {
      world.playSound(
          null,
          getX(),
          getY(),
          getZ(),
          NightbornSounds.CENSER_FLAIL_HISS,
          SoundCategory.PLAYERS,
          0.6F,
          0.9F + random.nextFloat() * 0.2F);
    }
    if (age % WISP_EVERY == 0) {
      world.spawnParticles(
          ParticleTypes.WHITE_SMOKE,
          getX(),
          getY() + radius() * 0.5,
          getZ(),
          2,
          radius() * 0.5,
          radius() * 0.3,
          radius() * 0.5,
          0.005);
    }
    weaken(world);
  }

  private void weaken(final ServerWorld world) {
    final double radius = radius();
    final Box reach =
        new Box(
            getX() - radius,
            getY(),
            getZ() - radius,
            getX() + radius,
            getY() + radius * 2.0,
            getZ() + radius);
    for (final LivingEntity living :
        world.getEntitiesByClass(LivingEntity.class, reach, Vampires::isVampire)) {
      if (SmokeCloud.inside(
          living.getX() - getX(),
          living.getZ() - getZ(),
          living.getBoundingBox().minY,
          living.getBoundingBox().maxY,
          getY(),
          radius)) {
        Weakened.add(living, WEAKENED_SOURCE, strength, lingerTicks);
      }
    }
  }

  @Override
  public boolean canHit() {
    return false;
  }

  @Override
  public boolean isAttackable() {
    return false;
  }

  @Override
  protected void readCustomDataFromNbt(final NbtCompound nbt) {}

  @Override
  protected void writeCustomDataToNbt(final NbtCompound nbt) {}

  @Override
  public void registerControllers(final AnimatableManager.ControllerRegistrar controllers) {
    controllers.add(
        new AnimationController<>(this, "drift", 0, state -> state.setAndContinue(DRIFT)));
  }

  @Override
  public AnimatableInstanceCache getAnimatableInstanceCache() {
    return cache;
  }
}
