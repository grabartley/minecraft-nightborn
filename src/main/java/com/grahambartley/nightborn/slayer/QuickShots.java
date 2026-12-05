package com.grahambartley.nightborn.slayer;

import com.grahambartley.nightborn.gun.GunItem;
import com.grahambartley.nightborn.gun.Gunfire;
import com.grahambartley.nightborn.skill.Powers;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;

public final class QuickShots {

  private QuickShots() {}

  static boolean ready(final ItemStack stack) {
    return stack.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(stack)
        || GunItem.loaded(stack);
  }

  public static Optional<Hand> loaded(final LivingEntity caster) {
    for (final Hand hand : Hand.values()) {
      if (ready(caster.getStackInHand(hand))) {
        return Optional.of(hand);
      }
    }
    return Optional.empty();
  }

  public static void fire(final LivingEntity caster, final QuickShotPower power) {
    if (!(caster.getWorld() instanceof ServerWorld world)) {
      return;
    }
    loaded(caster)
        .ifPresent(
            hand -> {
              final ItemStack stack = caster.getStackInHand(hand);
              caster.swingHand(hand, true);
              if (stack.getItem() instanceof GunItem) {
                Gunfire.fire(world, caster, hand, stack, power.divergence(), Powers.foe(caster));
              } else {
                ((CrossbowItem) stack.getItem())
                    .shootAll(
                        world,
                        caster,
                        hand,
                        stack,
                        power.speed(),
                        power.divergence(),
                        Powers.foe(caster));
              }
            });
  }
}
