package com.grahambartley.nightborn.mixin.client;

import com.grahambartley.nightborn.blood.BloodAttachment;
import com.grahambartley.nightborn.blood.BloodCapacity;
import com.grahambartley.nightborn.client.BloodBar;
import com.grahambartley.nightborn.client.HealthBar;
import com.grahambartley.nightborn.client.HealthBarLayout;
import com.grahambartley.nightborn.client.accessory.DuskTint;
import com.grahambartley.nightborn.vampire.Vampires;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
abstract class InGameHudMixin {

  @Shadow
  private PlayerEntity getCameraPlayer() {
    throw new AssertionError();
  }

  @Inject(method = "renderHealthBar", at = @At("HEAD"), cancellable = true)
  private void nightborn$oneBarForAnOldVampire(
      final DrawContext context,
      final PlayerEntity player,
      final int x,
      final int y,
      final int lines,
      final int regeneratingHeartIndex,
      final float maxHealth,
      final int lastHealth,
      final int health,
      final int absorption,
      final boolean blinking,
      final CallbackInfo ci) {
    if (HealthBarLayout.shows(Vampires.isVampire(player), player.getMaxHealth())) {
      HealthBar.draw(
          context,
          x,
          y,
          player.getHealth(),
          lastHealth,
          player.getMaxHealth(),
          player.getAbsorptionAmount(),
          blinking);
      ci.cancel();
    }
  }

  @ModifyExpressionValue(
      method = "renderStatusBars",
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/util/math/MathHelper;ceil(F)I",
              ordinal = 2))
  private int nightborn$oneRowForTheBar(final int rows) {
    final PlayerEntity player = getCameraPlayer();
    return player != null
            && HealthBarLayout.shows(Vampires.isVampire(player), player.getMaxHealth())
        ? 1
        : rows;
  }

  @Inject(method = "renderFood", at = @At("HEAD"), cancellable = true)
  private void nightborn$drawBlood(
      final DrawContext context,
      final PlayerEntity player,
      final int top,
      final int right,
      final CallbackInfo ci) {
    if (Vampires.isVampire(player)) {
      BloodBar.draw(context, BloodAttachment.get(player), BloodCapacity.of(player), top, right);
      ci.cancel();
    }
  }

  @Inject(method = "renderMiscOverlays", at = @At("TAIL"))
  private void nightborn$duskThroughSmokedLenses(
      final DrawContext context, final RenderTickCounter tickCounter, final CallbackInfo ci) {
    DuskTint.draw(context);
  }
}
