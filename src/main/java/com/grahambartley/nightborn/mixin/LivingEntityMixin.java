package com.grahambartley.nightborn.mixin;

import com.grahambartley.nightborn.accessory.FrostWard;
import com.grahambartley.nightborn.accessory.WornRefill;
import com.grahambartley.nightborn.age.Ageing;
import com.grahambartley.nightborn.batform.BatFlightMotion;
import com.grahambartley.nightborn.censer.CenserSwings;
import com.grahambartley.nightborn.clothing.Noticing;
import com.grahambartley.nightborn.coffin.CoffinLayout;
import com.grahambartley.nightborn.coffin.CoffinRise;
import com.grahambartley.nightborn.coffin.CoffinSleeperHold;
import com.grahambartley.nightborn.coffin.CoffinSleepers;
import com.grahambartley.nightborn.coffin.DaySleep;
import com.grahambartley.nightborn.config.NightbornConfig;
import com.grahambartley.nightborn.dismember.Crawling;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.LimbPenalties;
import com.grahambartley.nightborn.dismember.Wounds;
import com.grahambartley.nightborn.downed.DownedTargeting;
import com.grahambartley.nightborn.faith.Kindling;
import com.grahambartley.nightborn.fight.StrikeHealing;
import com.grahambartley.nightborn.gear.StakedFall;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.hunt.Hunts;
import com.grahambartley.nightborn.levitation.Levitation;
import com.grahambartley.nightborn.levitation.LevitationMotion;
import com.grahambartley.nightborn.occult.Hexes;
import com.grahambartley.nightborn.rank.Ranking;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.skill.DamageTaken;
import com.grahambartley.nightborn.skill.Mending;
import com.grahambartley.nightborn.skill.PowerTicks;
import com.grahambartley.nightborn.sun.ParasolShade;
import com.grahambartley.nightborn.vampire.Gloom;
import com.grahambartley.nightborn.vampire.VampireTicker;
import com.grahambartley.nightborn.vampire.Vampires;
import com.grahambartley.nightborn.vanish.Vanish;
import com.grahambartley.nightborn.vomit.Consumables;
import com.grahambartley.nightborn.vomit.Vomiting;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import java.util.Optional;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.PhantomEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {

  @Shadow @Final private static TrackedData<Optional<BlockPos>> SLEEPING_POSITION;

  @Shadow protected boolean jumping;

  @Inject(method = "swingHand(Lnet/minecraft/util/Hand;Z)V", at = @At("HEAD"))
  private void nightborn$censerLaysSmoke(
      final Hand hand, final boolean fromServerPlayer, final CallbackInfo ci) {
    CenserSwings.swung((LivingEntity) (Object) this, hand);
  }

  @Inject(method = "tick", at = @At("TAIL"))
  private void nightborn$tickVampire(final CallbackInfo ci) {
    final LivingEntity self = (LivingEntity) (Object) this;
    if (self.getWorld().isClient) {
      return;
    }
    Vanish.tick(self);
    Mending.tick(self);
    Wounds.tick(self);
    Dismemberment.tick(self);
    Crawling.tick(self);
    ParasolShade.tick(self, ServerConfigService.current().sun());
    PowerTicks.tick(self);
    if (Vampires.isVampire(self)) {
      VampireTicker.tick(self);
      if (self instanceof ServerPlayerEntity player) {
        Ageing.tick(player);
      }
    }
    if (self instanceof ServerPlayerEntity player) {
      Hunts.tick(player);
      Ranking.tick(player);
    }
  }

  @Inject(method = "tick", at = @At("TAIL"))
  private void nightborn$dropItemUseWhileHeldFromFighting(final CallbackInfo ci) {
    final LivingEntity self = (LivingEntity) (Object) this;
    if (self.isUsingItem() && Holds.stopsAttacks(self)) {
      self.clearActiveItem();
    }
  }

  @Inject(
      method = "canTarget(Lnet/minecraft/entity/LivingEntity;)Z",
      at = @At("HEAD"),
      cancellable = true)
  private void nightborn$phantomsIgnoreVampires(
      final LivingEntity target, final CallbackInfoReturnable<Boolean> cir) {
    if ((Object) this instanceof PhantomEntity && Vampires.isVampire(target)) {
      cir.setReturnValue(false);
    }
  }

  @Inject(
      method = "canTarget(Lnet/minecraft/entity/LivingEntity;)Z",
      at = @At("HEAD"),
      cancellable = true)
  private void nightborn$onlyHuntersTargetTheDowned(
      final LivingEntity target, final CallbackInfoReturnable<Boolean> cir) {
    if (DownedTargeting.spares((LivingEntity) (Object) this, target)) {
      cir.setReturnValue(false);
    }
  }

  @ModifyVariable(method = "setSprinting", at = @At("HEAD"), argsOnly = true)
  private boolean nightborn$noSprintOnOneLeg(final boolean sprinting) {
    return sprinting && !LimbPenalties.sprintBarred((LivingEntity) (Object) this);
  }

  @Inject(method = "getAttackDistanceScalingFactor", at = @At("RETURN"), cancellable = true)
  private void nightborn$noticedByHunters(
      final Entity observer, final CallbackInfoReturnable<Double> cir) {
    cir.setReturnValue(
        cir.getReturnValueD() * Noticing.towards((LivingEntity) (Object) this, observer));
  }

  @Inject(method = "travel", at = @At("HEAD"))
  private void nightborn$hoverWhileLevitating(final Vec3d movementInput, final CallbackInfo ci) {
    final LivingEntity self = (LivingEntity) (Object) this;
    if (LevitationMotion.drives(self)) {
      LevitationMotion.hover(self, movementInput);
    }
  }

  @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
  private void nightborn$flyAsABat(final Vec3d movementInput, final CallbackInfo ci) {
    final LivingEntity self = (LivingEntity) (Object) this;
    if (BatFlightMotion.drives(self)) {
      BatFlightMotion.travel(self, movementInput, jumping);
      ci.cancel();
    }
  }

  @Inject(method = "getMovementSpeed(F)F", at = @At("HEAD"), cancellable = true)
  private void nightborn$walkingPaceWhileLevitating(
      final float slipperiness, final CallbackInfoReturnable<Float> cir) {
    final LivingEntity self = (LivingEntity) (Object) this;
    if (!self.isOnGround() && Levitation.isLevitating(self)) {
      cir.setReturnValue(LevitationMotion.airSpeed(self));
    }
  }

  @ModifyVariable(
      method =
          "addStatusEffect(Lnet/minecraft/entity/effect/StatusEffectInstance;Lnet/minecraft/entity/Entity;)Z",
      at = @At("HEAD"),
      argsOnly = true)
  private StatusEffectInstance nightborn$gloomPassesSooner(final StatusEffectInstance effect) {
    return Gloom.lessen((LivingEntity) (Object) this, effect);
  }

  @ModifyVariable(method = "damage", at = @At("HEAD"), argsOnly = true)
  private float nightborn$wornDamage(final float amount, final DamageSource source) {
    return DamageTaken.scale((LivingEntity) (Object) this, source, amount);
  }

  @Inject(method = "damage", at = @At("HEAD"))
  private void nightborn$healthBeforeTheBlow(
      final DamageSource source,
      final float amount,
      final CallbackInfoReturnable<Boolean> cir,
      @Share("before") final LocalFloatRef before) {
    final LivingEntity self = (LivingEntity) (Object) this;
    before.set(self.getHealth() + self.getAbsorptionAmount());
  }

  @Inject(method = "damage", at = @At("RETURN"))
  private void nightborn$strikeHeals(
      final DamageSource source,
      final float amount,
      final CallbackInfoReturnable<Boolean> cir,
      @Share("before") final LocalFloatRef before) {
    final LivingEntity self = (LivingEntity) (Object) this;
    if (cir.getReturnValueZ() && !self.getWorld().isClient()) {
      StrikeHealing.struck(
          self,
          source,
          StrikeHealing.dealt(before.get(), self.getHealth() + self.getAbsorptionAmount()));
    }
  }

  @ModifyVariable(method = "heal", at = @At("HEAD"), argsOnly = true)
  private float nightborn$hexedHealing(final float amount) {
    final LivingEntity self = (LivingEntity) (Object) this;
    return Kindling.heal(self, Hexes.heal(self, amount));
  }

  @ModifyVariable(method = "updateLimbs(F)V", at = @At("HEAD"), argsOnly = true)
  private float nightborn$feetStillWhileLevitating(final float posDelta) {
    return Levitation.isLevitating((LivingEntity) (Object) this) ? 0.0F : posDelta;
  }

  @WrapOperation(
      method = "consumeItem",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/item/ItemStack;finishUsing(Lnet/minecraft/world/World;Lnet/minecraft/entity/LivingEntity;)Lnet/minecraft/item/ItemStack;"))
  private ItemStack nightborn$vampiresKeepNothingDown(
      final ItemStack stack,
      final World world,
      final LivingEntity user,
      final Operation<ItemStack> original) {
    if (user instanceof PlayerEntity player
        && Consumables.rejectedBy(stack, Vampires.isVampire(player))) {
      final NightbornConfig config = ServerConfigService.current();
      return Vomiting.swallow(player, stack, config.blood(), config.wards());
    }
    return original.call(stack, world, user);
  }

  @Inject(method = "setPositionInBed", at = @At("HEAD"), cancellable = true)
  private void nightborn$restInsideTheCoffin(final BlockPos pos, final CallbackInfo ci) {
    final LivingEntity self = (LivingEntity) (Object) this;
    CoffinSleepers.restingSpot(self.getWorld(), pos)
        .ifPresent(
            spot -> {
              self.setPosition(spot);
              ci.cancel();
            });
  }

  @Inject(method = "sleep", at = @At("TAIL"))
  private void nightborn$standInAStandingCoffin(final BlockPos pos, final CallbackInfo ci) {
    CoffinSleeperHold.hold((LivingEntity) (Object) this);
    DaySleep.lay((LivingEntity) (Object) this);
  }

  @Inject(method = "tick", at = @At("TAIL"))
  private void nightborn$holdTheSleeperInsideTheCoffin(final CallbackInfo ci) {
    CoffinSleeperHold.hold((LivingEntity) (Object) this);
  }

  @Inject(method = "tick", at = @At("TAIL"))
  private void nightborn$finishRisingFromTheCoffin(final CallbackInfo ci) {
    CoffinRise.tick((LivingEntity) (Object) this);
  }

  @Inject(method = "wakeUp", at = @At("HEAD"), cancellable = true)
  private void nightborn$riseBeforeAVampireMobWakes(final CallbackInfo ci) {
    final LivingEntity self = (LivingEntity) (Object) this;
    if (!(self instanceof PlayerEntity) && CoffinRise.deferWakeIntoRise(self)) {
      ci.cancel();
    }
  }

  @Inject(method = "getDimensions", at = @At("RETURN"), cancellable = true)
  private void nightborn$fitTheUprightSleeperInsideTheCoffin(
      final EntityPose pose, final CallbackInfoReturnable<EntityDimensions> cir) {
    if (pose == EntityPose.STANDING && CoffinSleepers.upright((LivingEntity) (Object) this)) {
      cir.setReturnValue(CoffinLayout.uprightSleeper(cir.getReturnValue()));
    }
  }

  @Inject(method = "getDimensions", at = @At("RETURN"), cancellable = true)
  private void nightborn$crawlLowWithNoLegs(
      final EntityPose pose, final CallbackInfoReturnable<EntityDimensions> cir) {
    cir.setReturnValue(
        Crawling.dimensions((LivingEntity) (Object) this, pose, cir.getReturnValue()));
  }

  @Inject(method = "onTrackedDataSet", at = @At("TAIL"))
  private void nightborn$refitWhenTheSleeperComesOrGoes(
      final TrackedData<?> data, final CallbackInfo ci) {
    if (SLEEPING_POSITION.equals(data)) {
      ((LivingEntity) (Object) this).calculateDimensions();
    }
  }

  @Inject(method = "canFreeze", at = @At("RETURN"), cancellable = true)
  private void nightborn$frostWardNeverFreezes(final CallbackInfoReturnable<Boolean> cir) {
    if (cir.getReturnValueZ() && FrostWard.warded((LivingEntity) (Object) this)) {
      cir.setReturnValue(false);
    }
  }

  @Inject(method = "sendEquipmentBreakStatus", at = @At("TAIL"))
  private void nightborn$refillBrokenTool(
      final Item item, final EquipmentSlot slot, final CallbackInfo ci) {
    if ((Object) this instanceof PlayerEntity player) {
      WornRefill.broke(player, item, slot);
    }
  }

  @Inject(method = "updatePostDeath", at = @At("HEAD"), cancellable = true)
  private void nightborn$holdStakedFall(final CallbackInfo ci) {
    if (StakedFall.tick((LivingEntity) (Object) this)) {
      ci.cancel();
    }
  }
}
