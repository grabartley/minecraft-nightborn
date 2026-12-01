package com.grahambartley.nightborn.mixin;

import com.grahambartley.nightborn.dismember.BeheadingMessage;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageTracker;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DamageTracker.class)
abstract class DamageTrackerMixin {

  @Shadow @Final private LivingEntity entity;

  @ModifyReturnValue(method = "getDeathMessage", at = @At("RETURN"))
  private Text nightborn$beheaded(final Text original) {
    return BeheadingMessage.of(entity, original);
  }
}
