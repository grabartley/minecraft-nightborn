package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.config.NightbornConfig;
import com.grahambartley.nightborn.server.ServerConfigService;
import java.util.Optional;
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
import org.jetbrains.annotations.Nullable;

public abstract class GunItem extends RangedWeaponItem {

  static final int USE_TICKS = 72000;
  static final int FIRE_COOLDOWN_TICKS = 10;

  protected GunItem(final Settings settings) {
    super(settings);
  }

  public abstract GunProfile profile(NightbornConfig config);

  public static Optional<GunProfile> profile(final ItemStack stack) {
    return stack.getItem() instanceof GunItem gun
        ? Optional.of(gun.profile(ServerConfigService.current()))
        : Optional.empty();
  }

  public static boolean loaded(final ItemStack stack) {
    return stack.getItem() instanceof GunItem && GunComponents.state(stack).loaded();
  }

  public static boolean reloading(final LivingEntity holder) {
    return holder.isUsingItem() && holder.getActiveItem().getItem() instanceof GunItem;
  }

  public static void attacking(final LivingEntity holder, final Hand attackingHand) {
    if (Reload.pausedBy(reloading(holder), holder.getActiveHand() != attackingHand)) {
      holder.clearActiveItem();
    }
  }

  @Override
  public Predicate<ItemStack> getProjectiles() {
    final GunProfile profile = profile(ServerConfigService.current());
    return stack -> stack.isIn(profile.rounds());
  }

  @Override
  public int getRange() {
    return profile(ServerConfigService.current()).trueBlocks();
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
    if (!(world instanceof ServerWorld) || !(entity instanceof LivingEntity holder)) {
      return;
    }
    Drowning.soak(stack, holder.isSubmergedInWater());
    if (holder.getMainHandStack() == stack || holder.getOffHandStack() == stack) {
      Unsteadiness.watch(holder, profile(ServerConfigService.current()));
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
    return Powder.fill(player, stack, cursor);
  }

  protected ProjectileEntity discharge(
      final ServerWorld world,
      final LivingEntity shooter,
      final Hand hand,
      final ItemStack gun,
      final GunState state,
      final float aimSpread,
      @Nullable final LivingEntity target) {
    final BallEntity ball = new BallEntity(world, shooter, state.round(), gun);
    final float spread =
        Math.max(aimSpread, Gunfire.spread(shooter, gun, profile(ServerConfigService.current())));
    if (target == null) {
      ball.setVelocity(
          shooter, shooter.getPitch(), shooter.getYaw(), 0.0F, BallFlight.SPEED, spread);
    } else {
      ball.setVelocity(
          target.getX() - ball.getX(),
          target.getBodyY(0.5) - ball.getY(),
          target.getZ() - ball.getZ(),
          BallFlight.SPEED,
          spread);
    }
    world.spawnEntity(ball);
    return ball;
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
}
