package com.grahambartley.nightborn.mixin;

import com.grahambartley.nightborn.dismember.BodyRuleData;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.HandRules;
import com.grahambartley.nightborn.dismember.LimbPenalties;
import com.grahambartley.nightborn.downed.DownedTargeting;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.mind.MindFeatures;
import com.grahambartley.nightborn.wheel.WheelHold;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEntity.class)
abstract class MobEntityMixin {

  @Shadow protected GoalSelector goalSelector;

  @Unique private boolean nightborn$heldByWheel;

  @Inject(method = "tickNewAi", at = @At("HEAD"))
  private void nightborn$forgetATargetThatGoesDown(final CallbackInfo ci) {
    DownedTargeting.forget((MobEntity) (Object) this);
  }

  @Inject(method = "tickNewAi", at = @At("HEAD"), cancellable = true)
  private void nightborn$standStillWhileMesmerised(final CallbackInfo ci) {
    if (MindFeatures.hold((MobEntity) (Object) this)) {
      ci.cancel();
    }
  }

  @Inject(method = "tickNewAi", at = @At("HEAD"))
  private void nightborn$dropGoalsWhileHeldFromFighting(final CallbackInfo ci) {
    final MobEntity self = (MobEntity) (Object) this;
    if (Holds.stopsAttacks(self)) {
      Holds.stillGoals(self);
    }
  }

  @WrapWithCondition(
      method = "tickNewAi",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/goal/GoalSelector;tick()V"))
  private boolean nightborn$noGoalsWhileHeldFromFighting(final GoalSelector goals) {
    return !Holds.stopsAttacks((MobEntity) (Object) this);
  }

  @WrapWithCondition(
      method = "tickNewAi",
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/entity/ai/goal/GoalSelector;tickGoals(Z)V"))
  private boolean nightborn$noGoalTicksWhileHeldFromFighting(
      final GoalSelector goals, final boolean everyTick) {
    return !Holds.stopsAttacks((MobEntity) (Object) this);
  }

  @Inject(method = "tickNewAi", at = @At("HEAD"))
  private void nightborn$faceAPlayerWithItsWheelOpen(final CallbackInfo ci) {
    nightborn$heldByWheel = WheelHold.holdIfOpen((MobEntity) (Object) this);
  }

  @WrapWithCondition(
      method = "tickNewAi",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/goal/GoalSelector;tick()V"))
  private boolean nightborn$noMovingGoalsWhileHeldByWheel(final GoalSelector goals) {
    return goals != goalSelector || !nightborn$heldByWheel;
  }

  @WrapWithCondition(
      method = "tickNewAi",
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/entity/ai/goal/GoalSelector;tickGoals(Z)V"))
  private boolean nightborn$noMovingGoalTicksWhileHeldByWheel(
      final GoalSelector goals, final boolean everyTick) {
    return goals != goalSelector || !nightborn$heldByWheel;
  }

  @ModifyReturnValue(method = "getMainArm", at = @At("RETURN"))
  private Arm nightborn$fightWithTheArmLeft(final Arm natural) {
    return HandRules.mainArm(natural, Dismemberment.state((MobEntity) (Object) this));
  }

  @ModifyReturnValue(method = "getAttackBox", at = @At("RETURN"))
  private Box nightborn$strikeCloserFromTheGround(final Box attack) {
    return LimbPenalties.attackBox((MobEntity) (Object) this, attack);
  }

  @Inject(method = "tryAttack", at = @At("HEAD"), cancellable = true)
  private void nightborn$noBlowsWithoutArms(
      final Entity target, final CallbackInfoReturnable<Boolean> cir) {
    final MobEntity self = (MobEntity) (Object) this;
    if (!HandRules.strikes(
        Dismemberment.state(self),
        BodyRuleData.rule(self.getWorld().getRegistryManager(), self.getType())
            .bitesWithoutArms())) {
      cir.setReturnValue(false);
    }
  }
}
