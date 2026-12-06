package com.grahambartley.nightborn.mixin;

import com.grahambartley.nightborn.censer.CenserSwings;
import com.grahambartley.nightborn.dismember.BodyRuleData;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.HandRules;
import com.grahambartley.nightborn.dismember.LimbPenalties;
import com.grahambartley.nightborn.downed.DownedTargeting;
import com.grahambartley.nightborn.fight.StrikeReach;
import com.grahambartley.nightborn.gear.HandCrossbowItem;
import com.grahambartley.nightborn.gun.GunItem;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.mind.MindFeatures;
import com.grahambartley.nightborn.trick.TrickSwings;
import com.grahambartley.nightborn.wheel.WheelHold;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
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

  @Inject(method = "tryAttack", at = @At("HEAD"))
  private void nightborn$attackBreaksAnOffHandReload(
      final Entity target, final CallbackInfoReturnable<Boolean> cir) {
    HandCrossbowItem.attacking((MobEntity) (Object) this, Hand.MAIN_HAND);
    GunItem.attacking((MobEntity) (Object) this, Hand.MAIN_HAND);
    TrickSwings.swing((MobEntity) (Object) this);
    CenserSwings.blow((MobEntity) (Object) this, target);
  }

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
  private boolean nightborn$noGoalsWhileHeld(final GoalSelector goals) {
    return runsGoals(goals);
  }

  @WrapWithCondition(
      method = "tickNewAi",
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/entity/ai/goal/GoalSelector;tickGoals(Z)V"))
  private boolean nightborn$noGoalTicksWhileHeld(
      final GoalSelector goals, final boolean everyTick) {
    return runsGoals(goals);
  }

  @Unique
  private boolean runsGoals(final GoalSelector goals) {
    return !Holds.stopsAttacks((MobEntity) (Object) this)
        && (goals != goalSelector || !nightborn$heldByWheel);
  }

  @Inject(method = "tickNewAi", at = @At("HEAD"))
  private void nightborn$faceAPlayerWithItsWheelOpen(final CallbackInfo ci) {
    nightborn$heldByWheel = WheelHold.holdIfOpen((MobEntity) (Object) this);
  }

  @ModifyReturnValue(method = "getMainArm", at = @At("RETURN"))
  private Arm nightborn$fightWithTheArmLeft(final Arm natural) {
    return HandRules.mainArm(natural, Dismemberment.state((MobEntity) (Object) this));
  }

  @ModifyReturnValue(method = "getAttackBox", at = @At("RETURN"))
  private Box nightborn$strikeCloserFromTheGround(final Box attack) {
    return LimbPenalties.attackBox((MobEntity) (Object) this, attack);
  }

  @ModifyReturnValue(method = "isInAttackRange", at = @At("RETURN"))
  private boolean nightborn$strikeByAPlayersReach(
      final boolean natural, final LivingEntity target) {
    return StrikeReach.inReach((MobEntity) (Object) this, target, natural);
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
