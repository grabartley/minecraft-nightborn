package com.grahambartley.nightborn.dismember;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;

public final class LostHands {

  private LostHands() {}

  static void onCut(final LivingEntity entity, final BodyState before, final BodyPart part) {
    if (part != BodyPart.RIGHT_ARM && part != BodyPart.LEFT_ARM) {
      return;
    }
    final Hand lost = HandRules.handOn(Handedness.natural(entity), before, part);
    drop(entity, take(entity, lost));
    if (lost == Hand.MAIN_HAND && HandRules.anyArm(Dismemberment.state(entity))) {
      entity.setStackInHand(Hand.MAIN_HAND, take(entity, Hand.OFF_HAND));
    }
  }

  static void tick(final LivingEntity entity) {
    if (HandRules.bothArms(Dismemberment.state(entity)) || entity.getOffHandStack().isEmpty()) {
      return;
    }
    final ItemStack held = take(entity, Hand.OFF_HAND);
    if (entity instanceof PlayerEntity player) {
      player.getInventory().insertStack(held);
    }
    drop(entity, held);
  }

  private static ItemStack take(final LivingEntity entity, final Hand hand) {
    final ItemStack held = entity.getStackInHand(hand);
    entity.setStackInHand(hand, ItemStack.EMPTY);
    return held;
  }

  private static void drop(final LivingEntity entity, final ItemStack stack) {
    if (!stack.isEmpty()) {
      entity.dropStack(stack);
    }
  }
}
