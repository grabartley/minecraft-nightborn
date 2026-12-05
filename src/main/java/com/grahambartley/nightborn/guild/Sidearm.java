package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.gear.HandCrossbowItem;
import com.grahambartley.nightborn.gear.HandShot;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public final class Sidearm {

  private ItemStack stack = ItemStack.EMPTY;

  static boolean reloads(
      final boolean held, final boolean loaded, final boolean boltsLeft, final boolean foeInReach) {
    return held && !loaded && boltsLeft && !foeInReach;
  }

  static boolean drops(final boolean hunting, final boolean foeInReach) {
    return !hunting || foeInReach;
  }

  static HunterAction shot(final Arm mainArm) {
    return mainArm == Arm.RIGHT
        ? HunterAction.HAND_CROSSBOW_SHOT_LEFT
        : HunterAction.HAND_CROSSBOW_SHOT_RIGHT;
  }

  static HunterAction reload(final Arm mainArm) {
    return mainArm == Arm.RIGHT
        ? HunterAction.HAND_CROSSBOW_RELOAD_LEFT
        : HunterAction.HAND_CROSSBOW_RELOAD_RIGHT;
  }

  public <T extends MobEntity & GuildFighter> ItemStack stack(
      final T hunter, final Optional<Identifier> bolt) {
    final ItemStack held = hunter.getOffHandStack();
    if (held.getItem() instanceof HandCrossbowItem) {
      stack = held;
    } else if (stack.isEmpty()) {
      stack = new ItemStack(GearItems.HAND_CROSSBOW);
    }
    final boolean loaded = hunter.belt().loaded();
    if (HandCrossbowItem.loaded(stack) != loaded) {
      HandCrossbowItem.loadedWith(stack, loaded ? bolt(bolt) : ItemStack.EMPTY);
    }
    return stack;
  }

  static boolean ready(final LivingEntity hunter) {
    return HandCrossbowItem.loaded(hunter.getOffHandStack()) && !HandCrossbowItem.reloading(hunter);
  }

  static boolean reloading(final LivingEntity hunter) {
    return HandCrossbowItem.reloading(hunter);
  }

  public <T extends MobEntity & GuildFighter> void tick(
      final T hunter, final Optional<Identifier> bolt, @Nullable final LivingEntity target) {
    final ItemStack held = hunter.getOffHandStack();
    final boolean foeInReach = target != null && hunter.isInAttackRange(target);
    if (reloading(hunter)) {
      if (!(held.getItem() instanceof HandCrossbowItem)
          || drops(target != null && target.isAlive(), foeInReach)) {
        hunter.clearActiveItem();
      } else if (hunter.getItemUseTime() >= HandCrossbowItem.pullTicks(held, hunter)) {
        hunter.clearActiveItem();
        if (hunter.belt().load()) {
          HandCrossbowItem.loadedWith(held, bolt(bolt));
        }
      }
      return;
    }
    if (target != null
        && target.isAlive()
        && reloads(
            held.getItem() instanceof HandCrossbowItem,
            hunter.belt().loaded(),
            hunter.belt().bolts() > 0,
            foeInReach)) {
      hunter.setCurrentHand(Hand.OFF_HAND);
    }
  }

  public static <T extends MobEntity & GuildFighter> boolean fire(
      final T hunter, final LivingEntity target, final float blur) {
    final ItemStack held = hunter.getOffHandStack();
    if (!ready(hunter) || !(held.getItem() instanceof HandCrossbowItem crossbow)) {
      return false;
    }
    crossbow.shootAll(
        hunter.getWorld(),
        hunter,
        Hand.OFF_HAND,
        held,
        HandShot.SPEED,
        HandShot.spread(blur),
        target);
    hunter.belt().unload();
    return true;
  }

  private static ItemStack bolt(final Optional<Identifier> bolt) {
    return bolt.flatMap(GuildData::item).map(ItemStack::new).orElse(ItemStack.EMPTY);
  }
}
