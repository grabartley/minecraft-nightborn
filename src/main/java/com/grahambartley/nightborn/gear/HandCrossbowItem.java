package com.grahambartley.nightborn.gear;

import com.grahambartley.nightborn.ammo.BoltItem;
import com.grahambartley.nightborn.config.GearSettings;
import com.grahambartley.nightborn.network.PlayerCues;
import com.grahambartley.nightborn.server.ServerConfigService;
import java.util.function.Predicate;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ChargedProjectilesComponent;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class HandCrossbowItem extends CrossbowItem implements GeoItem {

  public static final int DURABILITY = 300;
  public static final String SHOT = "shot";
  public static final String RELOAD = "reload";

  public static final Predicate<ItemStack> BOLTS =
      stack -> stack.getItem() instanceof ArrowItem || stack.getItem() instanceof BoltItem;

  private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

  public HandCrossbowItem(final Settings settings) {
    super(settings);
  }

  public static int pullTicks(final ItemStack stack, final LivingEntity user) {
    return HandShot.pullTicks(
        EnchantmentHelper.getCrossbowChargeTime(
            stack, user, HandShot.seconds(settings().handCrossbowReloadTicks())));
  }

  public static boolean loaded(final ItemStack stack) {
    return stack.getItem() instanceof HandCrossbowItem && isCharged(stack);
  }

  public static boolean reloading(final LivingEntity holder) {
    return holder.isUsingItem() && holder.getActiveItem().getItem() instanceof HandCrossbowItem;
  }

  public static void attacking(final LivingEntity holder, final Hand attackingHand) {
    if (HandShot.breaksReload(reloading(holder), holder.getActiveHand() == attackingHand)) {
      holder.clearActiveItem();
    }
  }

  public static ItemStack loadedWith(final ItemStack crossbow, final ItemStack bolt) {
    crossbow.set(
        DataComponentTypes.CHARGED_PROJECTILES,
        bolt.isEmpty()
            ? ChargedProjectilesComponent.DEFAULT
            : ChargedProjectilesComponent.of(bolt));
    return crossbow;
  }

  @Override
  public boolean canRepair(final ItemStack stack, final ItemStack ingredient) {
    return ingredient.isOf(Items.IRON_INGOT);
  }

  @Override
  public Predicate<ItemStack> getHeldProjectiles() {
    return BOLTS;
  }

  @Override
  public Predicate<ItemStack> getProjectiles() {
    return BOLTS;
  }

  @Override
  public TypedActionResult<ItemStack> use(
      final World world, final PlayerEntity user, final Hand hand) {
    final ItemStack stack = user.getStackInHand(hand);
    if (isCharged(stack)) {
      shootAll(world, user, hand, stack, HandShot.SPEED, 1.0F, null);
      return TypedActionResult.consume(stack);
    }
    return super.use(world, user, hand);
  }

  public static boolean rightArm(final LivingEntity holder, final Hand hand) {
    return (hand == Hand.MAIN_HAND) == (holder.getMainArm() == Arm.RIGHT);
  }

  @Override
  public void shootAll(
      final World world,
      final LivingEntity shooter,
      final Hand hand,
      final ItemStack stack,
      final float speed,
      final float divergence,
      final LivingEntity target) {
    super.shootAll(world, shooter, hand, stack, speed, divergence, target);
    if (shooter instanceof ServerPlayerEntity player) {
      PlayerCues.power(player, HandShot.clip(SHOT, rightArm(player, hand)));
    }
  }

  @Override
  protected ProjectileEntity createArrowEntity(
      final World world,
      final LivingEntity shooter,
      final ItemStack weapon,
      final ItemStack projectile,
      final boolean critical) {
    final ProjectileEntity shot =
        super.createArrowEntity(world, shooter, weapon, projectile, false);
    if (shot instanceof PersistentProjectileEntity bolt) {
      bolt.setCritical(false);
    }
    HandShots.mark(shot, settings().handCrossbowTrueBlocks());
    HandCrossbowEvents.SHOT.invoker().shot(shooter, shot);
    return shot;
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
    if (target == null) {
      super.shoot(shooter, projectile, index, speed, divergence, yaw, null);
    } else {
      projectile.setVelocity(
          target.getX() - shooter.getX(),
          target.getBodyY(0.5) - projectile.getY(),
          target.getZ() - shooter.getZ(),
          speed,
          divergence);
      shooter
          .getWorld()
          .playSound(
              null,
              shooter.getX(),
              shooter.getY(),
              shooter.getZ(),
              SoundEvents.ITEM_CROSSBOW_SHOOT,
              shooter.getSoundCategory(),
              1.0F,
              1.0F);
    }
    if (projectile instanceof PersistentProjectileEntity bolt) {
      bolt.setDamage(HandShot.baseDamage(settings().handCrossbowDamage(), speed));
    }
  }

  @Override
  public int getRange() {
    return settings().handCrossbowTrueBlocks();
  }

  @Override
  public void registerControllers(final AnimatableManager.ControllerRegistrar controllers) {}

  @Override
  public AnimatableInstanceCache getAnimatableInstanceCache() {
    return cache;
  }

  private static GearSettings settings() {
    return ServerConfigService.current().gear();
  }
}
