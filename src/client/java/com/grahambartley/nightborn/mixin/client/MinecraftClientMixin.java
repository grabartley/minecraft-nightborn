package com.grahambartley.nightborn.mixin.client;

import com.grahambartley.nightborn.blood.PreySense;
import com.grahambartley.nightborn.client.boss.BossArenaView;
import com.grahambartley.nightborn.client.censer.CenserAirSwing;
import com.grahambartley.nightborn.client.gear.CastAttack;
import com.grahambartley.nightborn.client.gear.FireOffHandKey;
import com.grahambartley.nightborn.client.sight.RevealView;
import com.grahambartley.nightborn.client.structure.NearbyStructure;
import com.grahambartley.nightborn.core.NightTime;
import com.grahambartley.nightborn.sound.GothicMusic;
import com.grahambartley.nightborn.vampire.VampireAttributes;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.MusicSound;
import net.minecraft.util.hit.HitResult;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
abstract class MinecraftClientMixin {

  @Shadow public ClientWorld world;

  @Shadow public ClientPlayerEntity player;

  @Shadow @Nullable public HitResult crosshairTarget;

  @Shadow protected int attackCooldown;

  @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
  private void nightborn$sensePrey(
      final Entity entity, final CallbackInfoReturnable<Boolean> info) {
    if (player != null
        && PreySense.reveals(
            VampireAttributes.value(player, VampireAttributes.PREY_SENSE),
            player.squaredDistanceTo(entity),
            entity instanceof LivingEntity,
            entity == player)) {
      info.setReturnValue(true);
    }
    if (RevealView.colour(entity).isPresent()) {
      info.setReturnValue(true);
    }
  }

  @Inject(method = "doAttack", at = @At("HEAD"))
  private void nightborn$swingTheCenserAtAir(final CallbackInfoReturnable<Boolean> info) {
    if (player != null && attackCooldown <= 0) {
      CenserAirSwing.swing(player, crosshairTarget);
    }
  }

  @Inject(method = "doAttack", at = @At("HEAD"), cancellable = true)
  private void nightborn$castTheChain(final CallbackInfoReturnable<Boolean> info) {
    if (player != null && CastAttack.takes(player)) {
      info.setReturnValue(false);
    }
  }

  @ModifyExpressionValue(
      method = "handleInputEvents",
      slice =
          @Slice(
              from =
                  @At(
                      value = "INVOKE",
                      target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z"),
              to =
                  @At(
                      value = "INVOKE",
                      target =
                          "Lnet/minecraft/client/network/ClientPlayerInteractionManager;stopUsingItem(Lnet/minecraft/entity/player/PlayerEntity;)V")),
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/client/option/KeyBinding;isPressed()Z",
              ordinal = 0))
  private boolean nightborn$fireOffHandKeyKeepsTheReload(final boolean useHeld) {
    return useHeld || player != null && FireOffHandKey.keepsUse(player);
  }

  @Inject(method = "getMusicType", at = @At("RETURN"), cancellable = true)
  private void nightborn$playGothicMusic(final CallbackInfoReturnable<MusicSound> info) {
    final boolean night =
        world != null
            && NightTime.isNight(world.getDimension().hasFixedTime(), world.getTimeOfDay());
    info.setReturnValue(
        GothicMusic.choose(
            info.getReturnValue(), BossArenaView.music(), NearbyStructure.music(), night));
  }
}
