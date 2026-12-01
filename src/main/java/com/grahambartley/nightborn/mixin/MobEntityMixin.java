package com.grahambartley.nightborn.mixin;

import com.grahambartley.nightborn.dismember.BodyRuleData;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.HandRules;
import com.grahambartley.nightborn.downed.DownedTargeting;
import com.grahambartley.nightborn.mind.MindFeatures;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEntity.class)
abstract class MobEntityMixin {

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

  @ModifyReturnValue(method = "getMainArm", at = @At("RETURN"))
  private Arm nightborn$fightWithTheArmLeft(final Arm natural) {
    return HandRules.mainArm(natural, Dismemberment.state((MobEntity) (Object) this));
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
