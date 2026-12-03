package com.grahambartley.nightborn.balance.mixin;

import com.grahambartley.nightborn.balance.BalancePlayer;
import com.mojang.authlib.GameProfile;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.network.packet.c2s.common.SyncedClientOptions;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FakePlayer.class)
abstract class FakePlayerMixin extends ServerPlayerEntity {

  private FakePlayerMixin(
      final MinecraftServer server,
      final ServerWorld world,
      final GameProfile profile,
      final SyncedClientOptions options) {
    super(server, world, profile, options);
  }

  @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
  private void nightbornBalance$tickLikeAPlayer(final CallbackInfo info) {
    if ((Object) this instanceof BalancePlayer) {
      super.tick();
      info.cancel();
    }
  }

  @Inject(method = "isInvulnerableTo", at = @At("HEAD"), cancellable = true)
  private void nightbornBalance$hurtLikeAPlayer(
      final DamageSource source, final CallbackInfoReturnable<Boolean> info) {
    if ((Object) this instanceof BalancePlayer) {
      info.setReturnValue(super.isInvulnerableTo(source));
    }
  }
}
