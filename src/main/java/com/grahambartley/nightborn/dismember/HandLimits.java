package com.grahambartley.nightborn.dismember;

import com.grahambartley.nightborn.gear.GearTags;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;

public final class HandLimits {

  private HandLimits() {}

  static void register() {
    UseItemCallback.EVENT.register(
        (player, world, hand) -> {
          final ItemStack stack = player.getStackInHand(hand);
          return mayUse(player, stack)
              ? TypedActionResult.pass(stack)
              : TypedActionResult.fail(stack);
        });
    AttackEntityCallback.EVENT.register(
        (player, world, hand, entity, hit) ->
            armless(player) ? ActionResult.FAIL : ActionResult.PASS);
    AttackBlockCallback.EVENT.register(
        (player, world, hand, pos, direction) ->
            armless(player) ? ActionResult.FAIL : ActionResult.PASS);
  }

  public static boolean mayUse(final LivingEntity entity, final ItemStack stack) {
    return HandRules.mayUse(Dismemberment.state(entity), twoHanded(stack), stack.getUseAction());
  }

  public static boolean wields(final LivingEntity entity, final ItemStack stack) {
    return HandRules.wields(Dismemberment.state(entity), twoHanded(stack));
  }

  public static boolean wields(final LivingEntity entity, final Item item) {
    return HandRules.wields(
        Dismemberment.state(entity), item.getRegistryEntry().isIn(GearTags.TWO_HANDED));
  }

  public static boolean armless(final LivingEntity entity) {
    return !HandRules.anyArm(Dismemberment.state(entity));
  }

  public static boolean bothArms(final LivingEntity entity) {
    return HandRules.bothArms(Dismemberment.state(entity));
  }

  private static boolean twoHanded(final ItemStack stack) {
    return stack.isIn(GearTags.TWO_HANDED);
  }
}
