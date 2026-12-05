package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.sound.NightbornSounds;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

public class CleaningKitItem extends Item {

  public static final int USES = 32;
  static final int USE_TICKS = 72000;

  public CleaningKitItem(final Settings settings) {
    super(settings);
  }

  public static boolean cleans(final GunState state) {
    return state.fouling() > 0;
  }

  public static boolean done(final int usedTicks, final int cleaningTicks) {
    return usedTicks >= cleaningTicks;
  }

  public static Optional<Hand> gunHand(final LivingEntity holder, final Hand kitHand) {
    final Hand other = kitHand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND;
    final ItemStack gun = holder.getStackInHand(other);
    return gun.getItem() instanceof GunItem && cleans(GunComponents.state(gun))
        ? Optional.of(other)
        : Optional.empty();
  }

  @Override
  public TypedActionResult<ItemStack> use(
      final World world, final PlayerEntity user, final Hand hand) {
    final ItemStack kit = user.getStackInHand(hand);
    final Optional<Hand> gun = gunHand(user, hand);
    if (gun.isEmpty()) {
      return TypedActionResult.fail(kit);
    }
    user.setCurrentHand(hand);
    if (!world.isClient()) {
      world.playSound(
          null,
          user.getX(),
          user.getY(),
          user.getZ(),
          NightbornSounds.GUN_CLEAN,
          SoundCategory.PLAYERS,
          1.0F,
          1.0F);
      GunCues.shown(user, gun.get(), GunCues.CLEAN);
    }
    return TypedActionResult.consume(kit);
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
      final World world, final LivingEntity user, final ItemStack kit, final int remaining) {
    if (world.isClient()
        || !done(
            getMaxUseTime(kit, user) - remaining,
            ServerConfigService.current().guns().gunCleaningTicks())) {
      return;
    }
    gunHand(user, user.getActiveHand())
        .ifPresent(
            hand -> {
              final ItemStack gun = user.getStackInHand(hand);
              GunComponents.set(gun, GunComponents.state(gun).cleaned());
              kit.damage(1, user, LivingEntity.getSlotForHand(user.getActiveHand()));
            });
    user.stopUsingItem();
  }
}
