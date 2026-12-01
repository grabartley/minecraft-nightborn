package com.grahambartley.nightborn.mixin;

import com.grahambartley.nightborn.dismember.HandLimits;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
abstract class ItemStackMixin {

  @Inject(method = "useOnBlock", at = @At("HEAD"), cancellable = true)
  private void nightborn$noHandToUseItOnABlock(
      final ItemUsageContext context, final CallbackInfoReturnable<ActionResult> cir) {
    final PlayerEntity player = context.getPlayer();
    if (player != null && HandLimits.armless(player)) {
      cir.setReturnValue(ActionResult.PASS);
    }
  }

  @Inject(method = "useOnEntity", at = @At("HEAD"), cancellable = true)
  private void nightborn$noHandToUseItOnACreature(
      final PlayerEntity user,
      final LivingEntity entity,
      final Hand hand,
      final CallbackInfoReturnable<ActionResult> cir) {
    if (HandLimits.armless(user)) {
      cir.setReturnValue(ActionResult.PASS);
    }
  }
}
