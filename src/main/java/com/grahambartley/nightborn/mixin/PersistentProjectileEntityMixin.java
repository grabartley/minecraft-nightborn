package com.grahambartley.nightborn.mixin;

import com.grahambartley.nightborn.coating.Coatings;
import com.grahambartley.nightborn.gear.HandShots;
import com.grahambartley.nightborn.gear.ShotInterrupts;
import com.grahambartley.nightborn.gear.VampireBane;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PersistentProjectileEntity.class)
abstract class PersistentProjectileEntityMixin {

  @Shadow private double damage;

  @Unique private double nightborn$baseDamage;

  @Inject(method = "onEntityHit", at = @At("HEAD"))
  private void nightborn$handShotLandsThroughImmunity(
      final EntityHitResult hit, final CallbackInfo ci) {
    ShotInterrupts.landsThroughImmunity(
        (PersistentProjectileEntity) (Object) this, hit.getEntity());
  }

  @Inject(method = "onEntityHit", at = @At("HEAD"))
  private void nightborn$addBane(final EntityHitResult hit, final CallbackInfo ci) {
    final PersistentProjectileEntity self = (PersistentProjectileEntity) (Object) this;
    nightborn$baseDamage = damage;
    damage =
        VampireBane.projectileBase(
            nightborn$baseDamage,
            VampireBane.ammoBonus(self.getItemStack(), hit.getEntity()),
            self.getVelocity().length());
  }

  @Inject(method = "onEntityHit", at = @At("RETURN"))
  private void nightborn$restoreDamage(final EntityHitResult hit, final CallbackInfo ci) {
    damage = nightborn$baseDamage;
    nightborn$spendCoating();
  }

  @Inject(method = "getGravity", at = @At("RETURN"), cancellable = true)
  private void nightborn$handShotFliesTrue(final CallbackInfoReturnable<Double> cir) {
    cir.setReturnValue(
        HandShots.gravity((PersistentProjectileEntity) (Object) this, cir.getReturnValueD()));
  }

  @Inject(method = "onBlockHit", at = @At("HEAD"))
  private void nightborn$coatingSpentOnBlock(final BlockHitResult hit, final CallbackInfo ci) {
    nightborn$spendCoating();
  }

  @Unique
  private void nightborn$spendCoating() {
    final PersistentProjectileEntity self = (PersistentProjectileEntity) (Object) this;
    if (!self.getWorld().isClient && Coatings.isCoatedAmmo(self.getItemStack())) {
      self.getItemStack().remove(Coatings.COAT);
    }
  }
}
