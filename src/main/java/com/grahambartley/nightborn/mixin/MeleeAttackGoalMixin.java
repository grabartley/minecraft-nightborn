package com.grahambartley.nightborn.mixin;

import com.grahambartley.nightborn.dismember.LimbPenalties;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.mob.PathAwareEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MeleeAttackGoal.class)
abstract class MeleeAttackGoalMixin {

  @Shadow @Final protected PathAwareEntity mob;

  @Shadow private int cooldown;

  @Inject(method = "resetCooldown", at = @At("TAIL"))
  private void nightborn$slowerBlowsWithTheOffHand(final CallbackInfo ci) {
    cooldown = LimbPenalties.meleeCooldown(mob, cooldown);
  }
}
