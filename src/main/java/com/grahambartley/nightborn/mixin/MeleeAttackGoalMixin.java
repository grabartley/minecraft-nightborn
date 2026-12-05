package com.grahambartley.nightborn.mixin;

import com.grahambartley.nightborn.dismember.LimbPenalties;
import com.grahambartley.nightborn.fight.MeleePace;
import com.grahambartley.nightborn.trick.CastRules;
import com.grahambartley.nightborn.trick.ChangeRules;
import com.grahambartley.nightborn.trick.FormChanges;
import com.grahambartley.nightborn.trick.TrickCasts;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.mob.PathAwareEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MeleeAttackGoal.class)
abstract class MeleeAttackGoalMixin {

  @Shadow @Final protected PathAwareEntity mob;

  @Shadow private int cooldown;

  @Shadow
  protected abstract boolean canAttack(LivingEntity target);

  @Inject(method = "tick", at = @At("HEAD"))
  private void nightborn$paceAfterAFormChange(final CallbackInfo ci) {
    paceAfterAChange();
  }

  @Inject(method = "start", at = @At("TAIL"))
  private void nightborn$paceAfterAChangeOnStart(final CallbackInfo ci) {
    paceAfterAChange();
  }

  @Unique
  private void paceAfterAChange() {
    FormChanges.takeChange(mob)
        .ifPresent(
            finishedAt ->
                cooldown =
                    Math.max(
                        cooldown,
                        ChangeRules.paceLeft(
                            finishedAt,
                            mob.getWorld().getTime(),
                            LimbPenalties.meleeCooldown(mob, MeleePace.cooldown(mob, 0)))));
  }

  @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
  private void nightborn$castInsteadOfABlow(final LivingEntity target, final CallbackInfo ci) {
    if (!TrickCasts.castsNow(mob)) {
      return;
    }
    ci.cancel();
    if (CastRules.castsInsteadOfBlow(
        true, canAttack(target), TrickCasts.casting(mob), TrickCasts.cooling(mob))) {
      TrickCasts.start(mob);
    }
  }

  @Inject(method = "resetCooldown", at = @At("TAIL"))
  private void nightborn$strikePace(final CallbackInfo ci) {
    cooldown = LimbPenalties.meleeCooldown(mob, MeleePace.cooldown(mob, cooldown));
  }
}
