package com.grahambartley.nightborn.thrall;

import com.grahambartley.nightborn.boss.UntouchableBossGoal;
import com.grahambartley.nightborn.challenge.Deed;
import com.grahambartley.nightborn.challenge.DeedKinds;
import com.grahambartley.nightborn.challenge.Deeds;
import com.grahambartley.nightborn.name.MobNaming;
import com.grahambartley.nightborn.name.NameBearer;
import com.grahambartley.nightborn.raid.HouseGuardGoal;
import com.grahambartley.nightborn.raid.HouseGuards;
import com.grahambartley.nightborn.servant.Servant;
import com.grahambartley.nightborn.servant.ServantDeaths;
import com.grahambartley.nightborn.servant.Servants;
import com.grahambartley.nightborn.servant.Stance;
import com.grahambartley.nightborn.servant.Stanced;
import com.grahambartley.nightborn.servant.goal.StanceFollowGoal;
import com.grahambartley.nightborn.servant.goal.StancePostGoal;
import com.grahambartley.nightborn.servant.goal.StanceTargetGoal;
import com.grahambartley.nightborn.servant.job.DayWorker;
import com.grahambartley.nightborn.servant.job.JobOrder;
import com.grahambartley.nightborn.servant.job.goal.FetchBloodGoal;
import com.grahambartley.nightborn.servant.job.goal.GatherGoal;
import com.grahambartley.nightborn.servant.job.goal.ScoutGoal;
import com.grahambartley.nightborn.servant.job.goal.StandWatchGoal;
import com.grahambartley.nightborn.servant.job.goal.WatchTargetGoal;
import com.grahambartley.nightborn.vampire.Vampires;
import com.grahambartley.nightborn.wheel.CommandWheel;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.VillagerData;
import net.minecraft.village.VillagerDataContainer;
import net.minecraft.village.VillagerProfession;
import net.minecraft.village.VillagerType;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class ThrallEntity extends PathAwareEntity
    implements VillagerDataContainer, Servant, NameBearer, DayWorker, Stanced {

  static final int CHECK_BOND_TICKS = 20;

  private static final TrackedData<VillagerData> VILLAGER_DATA =
      DataTracker.registerData(ThrallEntity.class, TrackedDataHandlerRegistry.VILLAGER_DATA);
  private static final TrackedData<Optional<UUID>> OWNER_UUID =
      DataTracker.registerData(ThrallEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);

  private static final String OWNER = "Owner";
  private static final String MODE = "Mode";
  private static final String POST = "Post";
  private static final String VILLAGER = "VillagerData";
  private static final String MEMORY = "VillagerMemory";
  private static final String JOB = "Job";
  private static final String HOUSE = "House";

  private Stance mode = Stance.FOLLOW;
  @Nullable private BlockPos post;
  private VillagerMemory memory = VillagerMemory.NONE;
  private final SimpleInventory carried = new SimpleInventory(DayWorker.CARRY_SLOTS);
  @Nullable private JobOrder job;
  @Nullable private BlockPos house;

  public ThrallEntity(final EntityType<? extends PathAwareEntity> type, final World world) {
    super(type, world);
    setCanPickUpLoot(false);
  }

  public static DefaultAttributeContainer.Builder createThrallAttributes() {
    return MobEntity.createMobAttributes()
        .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
        .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.5)
        .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0)
        .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 3.0);
  }

  @Override
  protected void initDataTracker(final DataTracker.Builder builder) {
    super.initDataTracker(builder);
    builder.add(VILLAGER_DATA, new VillagerData(VillagerType.PLAINS, VillagerProfession.NONE, 1));
    builder.add(OWNER_UUID, Optional.empty());
  }

  @Override
  protected void initGoals() {
    goalSelector.add(0, new SwimGoal(this));
    goalSelector.add(1, new MeleeAttackGoal(this, 1.0, true));
    goalSelector.add(2, new ScoutGoal<>(this));
    goalSelector.add(2, new GatherGoal<>(this));
    goalSelector.add(2, new FetchBloodGoal<>(this));
    goalSelector.add(2, new StandWatchGoal<>(this));
    goalSelector.add(3, new StancePostGoal(this, this));
    goalSelector.add(4, new StanceFollowGoal(this, this));
    goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
    goalSelector.add(8, new LookAroundGoal(this));
    targetSelector.add(0, new UntouchableBossGoal(this));
    targetSelector.add(1, new StanceTargetGoal(this, this));
    targetSelector.add(
        1,
        new HouseGuardGoal(
            this,
            this::house,
            () -> true,
            () -> playSound(SoundEvents.ENTITY_VILLAGER_NO, getSoundVolume(), getSoundPitch())));
    targetSelector.add(2, new WatchTargetGoal<>(this));
  }

  public void bind(final UUID boundTo, final VillagerData data, final VillagerMemory kept) {
    dataTracker.set(OWNER_UUID, Optional.of(boundTo));
    setVillagerData(data);
    memory = kept;
    mode = Stance.FOLLOW;
    post = getBlockPos();
    job = null;
    setPersistent();
  }

  public void keepHouse(final BlockPos home) {
    house = home.toImmutable();
    order(Stance.STAY);
    setPersistent();
  }

  public Optional<BlockPos> house() {
    return Optional.ofNullable(house);
  }

  @Override
  protected ActionResult interactMob(final PlayerEntity player, final Hand hand) {
    return isAlive() ? CommandWheel.use(player, hand, this) : ActionResult.PASS;
  }

  @Override
  public void tick() {
    super.tick();
    MobNaming.ensure(this);
    if (age % CHECK_BOND_TICKS == 0 && isAlive() && getWorld() instanceof ServerWorld world) {
      Thralls.checkBond(world, this);
    }
  }

  @Override
  public void onDeath(final DamageSource source) {
    super.onDeath(source);
    if (getWorld() instanceof ServerWorld world) {
      owner().ifPresent(id -> ThrallRegistry.of(world.getServer()).free(id, getUuid()));
      Deeds.record(world.getServer(), owner(), Deed.of(DeedKinds.THRALL_LOST));
      ServantDeaths.tell(this, owner());
    }
  }

  @Override
  protected void dropInventory() {
    super.dropInventory();
    for (final ItemStack stack : carried.clearToList()) {
      dropStack(stack);
    }
  }

  @Override
  public Optional<UUID> namedBy() {
    return owner();
  }

  @Override
  protected SoundEvent getAmbientSound() {
    return SoundEvents.ENTITY_VILLAGER_AMBIENT;
  }

  @Override
  protected SoundEvent getHurtSound(final DamageSource source) {
    return SoundEvents.ENTITY_VILLAGER_HURT;
  }

  @Override
  protected SoundEvent getDeathSound() {
    return SoundEvents.ENTITY_VILLAGER_DEATH;
  }

  @Override
  public float getSoundPitch() {
    return super.getSoundPitch() * 0.8F;
  }

  @Override
  public boolean cannotDespawn() {
    return true;
  }

  @Override
  public boolean canImmediatelyDespawn(final double distanceSquared) {
    return false;
  }

  @Override
  public VillagerData getVillagerData() {
    return dataTracker.get(VILLAGER_DATA);
  }

  @Override
  public void setVillagerData(final VillagerData data) {
    dataTracker.set(VILLAGER_DATA, data);
  }

  @Override
  public Optional<UUID> owner() {
    return dataTracker.get(OWNER_UUID);
  }

  public boolean isOwnedBy(final LivingEntity entity) {
    return Servants.serves(this, entity);
  }

  @Nullable
  public LivingEntity ownerHere() {
    return Servants.masterHere(this);
  }

  public VillagerMemory memory() {
    return memory;
  }

  public Stance mode() {
    return mode;
  }

  @Override
  public Optional<Stance> stance() {
    return Optional.of(mode);
  }

  @Override
  @Nullable
  public LivingEntity leaderHere() {
    return ownerHere();
  }

  @Override
  public boolean guardsAgainst(final LivingEntity intruder) {
    return HouseGuards.guardsAgainst(
        intruder instanceof Monster, Vampires.isVampire(intruder), house != null);
  }

  @Override
  public BlockPos post() {
    return post == null ? getBlockPos() : post;
  }

  public void order(final Stance next) {
    mode = next;
    post = getBlockPos().toImmutable();
    job = null;
    getNavigation().stop();
  }

  @Override
  public Optional<JobOrder> job() {
    return Optional.ofNullable(job);
  }

  @Override
  public void assign(final JobOrder order) {
    job = order;
    mode = Stance.STAY;
    post = order.place();
    getNavigation().stop();
  }

  @Override
  public void dismiss() {
    job = null;
    mode = Stance.STAY;
  }

  @Override
  public SimpleInventory getInventory() {
    return carried;
  }

  @Override
  public void writeCustomDataToNbt(final NbtCompound nbt) {
    super.writeCustomDataToNbt(nbt);
    owner().ifPresent(id -> nbt.putUuid(OWNER, id));
    nbt.putString(MODE, mode.name());
    if (post != null) {
      nbt.put(POST, NbtHelper.fromBlockPos(post));
    }
    VillagerData.CODEC
        .encodeStart(NbtOps.INSTANCE, getVillagerData())
        .result()
        .ifPresent(encoded -> nbt.put(VILLAGER, encoded));
    nbt.put(MEMORY, memory.write(new NbtCompound(), getRegistryManager().getOps(NbtOps.INSTANCE)));
    if (job != null) {
      JobOrder.CODEC
          .encodeStart(NbtOps.INSTANCE, job)
          .result()
          .ifPresent(saved -> nbt.put(JOB, saved));
    }
    if (house != null) {
      nbt.put(HOUSE, NbtHelper.fromBlockPos(house));
    }
    writeInventory(nbt, getRegistryManager());
  }

  @Override
  public void readCustomDataFromNbt(final NbtCompound nbt) {
    super.readCustomDataFromNbt(nbt);
    dataTracker.set(
        OWNER_UUID, nbt.containsUuid(OWNER) ? Optional.of(nbt.getUuid(OWNER)) : Optional.empty());
    mode = Stance.byName(nbt.getString(MODE));
    post = NbtHelper.toBlockPos(nbt, POST).orElse(null);
    house = NbtHelper.toBlockPos(nbt, HOUSE).orElse(null);
    if (nbt.contains(VILLAGER)) {
      VillagerData.CODEC
          .parse(NbtOps.INSTANCE, nbt.get(VILLAGER))
          .result()
          .ifPresent(this::setVillagerData);
    }
    memory =
        VillagerMemory.read(nbt.getCompound(MEMORY), getRegistryManager().getOps(NbtOps.INSTANCE));
    job =
        nbt.contains(JOB)
            ? JobOrder.CODEC.parse(NbtOps.INSTANCE, nbt.get(JOB)).result().orElse(null)
            : null;
    readInventory(nbt, getRegistryManager());
  }
}
