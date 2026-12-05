package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.server.ServerConfigService;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ClickType;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.util.GeckoLibUtil;

public class PistolItem extends RangedWeaponItem implements GeoItem {

  public static final int DURABILITY = 200;
  static final int USE_TICKS = 72000;
  static final int FIRE_COOLDOWN_TICKS = 10;
  static final String CONTROLLER = "lock";

  private static final Predicate<ItemStack> ROUNDS = stack -> stack.isIn(GunTags.PISTOL_ROUNDS);

  private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

  public PistolItem(final Settings settings) {
    super(settings);
  }

  public static boolean loaded(final ItemStack stack) {
    return stack.getItem() instanceof PistolItem && GunComponents.state(stack).loaded();
  }

  public static boolean reloading(final LivingEntity holder) {
    return holder.isUsingItem() && holder.getActiveItem().getItem() instanceof PistolItem;
  }

  public static void attacking(final LivingEntity holder, final Hand attackingHand) {
    if (Reload.pausedBy(reloading(holder), holder.getActiveHand() != attackingHand)) {
      holder.clearActiveItem();
    }
  }

  @Override
  public Predicate<ItemStack> getProjectiles() {
    return ROUNDS;
  }

  @Override
  public int getRange() {
    return ServerConfigService.current().guns().pistolTrueBlocks();
  }

  @Override
  public TypedActionResult<ItemStack> use(
      final World world, final PlayerEntity user, final Hand hand) {
    final ItemStack stack = user.getStackInHand(hand);
    if (GunComponents.state(stack).loaded()) {
      if (world instanceof ServerWorld server) {
        Gunfire.fire(server, user, hand, stack, 0.0F, null);
        user.getItemCooldownManager().set(this, FIRE_COOLDOWN_TICKS);
      }
      return TypedActionResult.consume(stack);
    }
    if (world.isClient() || Reloader.canStart(user, stack)) {
      user.setCurrentHand(hand);
      return TypedActionResult.consume(stack);
    }
    Reloader.click(user);
    return TypedActionResult.fail(stack);
  }

  @Override
  public int getMaxUseTime(final ItemStack stack, final LivingEntity user) {
    return USE_TICKS;
  }

  @Override
  public UseAction getUseAction(final ItemStack stack) {
    return UseAction.NONE;
  }

  @Override
  public void usageTick(
      final World world, final LivingEntity user, final ItemStack stack, final int remaining) {
    if (!world.isClient()) {
      Reloader.tick(user, stack, getMaxUseTime(stack, user) - remaining);
    }
  }

  @Override
  public void inventoryTick(
      final ItemStack stack,
      final World world,
      final Entity entity,
      final int slot,
      final boolean selected) {
    if (!(world instanceof ServerWorld server) || !(entity instanceof LivingEntity holder)) {
      return;
    }
    GeoItem.getOrAssignId(stack, server);
    Drowning.soak(stack, holder.isSubmergedInWater());
    if (holder.getMainHandStack() == stack || holder.getOffHandStack() == stack) {
      Unsteadiness.watch(holder, ServerConfigService.current().guns());
    }
  }

  @Override
  public boolean onClicked(
      final ItemStack stack,
      final ItemStack cursor,
      final Slot slot,
      final ClickType click,
      final PlayerEntity player,
      final StackReference cursorReference) {
    if (click != ClickType.RIGHT || !cursor.isOf(Items.GUNPOWDER) || !slot.canTakePartial(player)) {
      return false;
    }
    Powder.fill(player, stack, cursor);
    return true;
  }

  @Override
  public boolean canRepair(final ItemStack stack, final ItemStack ingredient) {
    return ingredient.isOf(Items.IRON_INGOT);
  }

  @Override
  protected void shoot(
      final LivingEntity shooter,
      final ProjectileEntity projectile,
      final int index,
      final float speed,
      final float divergence,
      final float yaw,
      final LivingEntity target) {
    projectile.setVelocity(
        shooter, shooter.getPitch(), shooter.getYaw() + yaw, 0.0F, speed, divergence);
  }

  @Override
  public void registerControllers(final AnimatableManager.ControllerRegistrar controllers) {
    final int[] seenSparks = {-1};
    controllers.add(
        new AnimationController<>(
            this,
            CONTROLLER,
            0,
            state -> {
              final ItemStack stack = state.getData(DataTickets.ITEMSTACK);
              final GunState gun = stack == null ? GunState.EMPTY : GunComponents.state(stack);
              final boolean sparked = PistolClips.sparked(seenSparks[0], gun.sparks());
              seenSparks[0] = gun.sparks();
              return state.setAndContinue(
                  PistolClips.next(
                      state.getController().getCurrentRawAnimation(), gun.loaded(), sparked));
            }));
  }

  @Override
  public AnimatableInstanceCache getAnimatableInstanceCache() {
    return cache;
  }
}
