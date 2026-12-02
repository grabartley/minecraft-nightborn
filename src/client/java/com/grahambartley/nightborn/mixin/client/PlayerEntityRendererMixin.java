package com.grahambartley.nightborn.mixin.client;

import com.grahambartley.nightborn.batform.BatForm;
import com.grahambartley.nightborn.client.anim.PlayerClips;
import com.grahambartley.nightborn.client.wound.FirstPersonArm;
import com.grahambartley.nightborn.client.wound.LimbPass;
import com.grahambartley.nightborn.client.wound.PlayerLimbFeature;
import com.grahambartley.nightborn.client.wound.WoundedRigs;
import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.occult.MistForm;
import com.grahambartley.nightborn.render.BatFormRenderers;
import com.grahambartley.nightborn.render.LostLimbs;
import com.grahambartley.nightborn.render.MistFormRenderer;
import com.grahambartley.nightborn.render.PlayerRigRenderer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
abstract class PlayerEntityRendererMixin {

  @Unique private PlayerRigRenderer nightborn$rig;
  @Unique private BatFormRenderers nightborn$batForm;
  @Unique private MistFormRenderer nightborn$mist;

  @Inject(method = "<init>", at = @At("RETURN"))
  private void nightborn$buildRigRenderer(
      final EntityRendererFactory.Context context, final boolean slim, final CallbackInfo ci) {
    nightborn$rig = new PlayerRigRenderer(context, slim);
    nightborn$batForm = new BatFormRenderers(context);
    nightborn$mist = new MistFormRenderer(context);
  }

  @Inject(
      method =
          "render(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
      at = @At("HEAD"),
      cancellable = true)
  private void nightborn$playRigClips(
      final AbstractClientPlayerEntity player,
      final float yaw,
      final float tickDelta,
      final MatrixStack matrices,
      final VertexConsumerProvider vertexConsumers,
      final int light,
      final CallbackInfo ci) {
    if (MistForm.on(player)) {
      nightborn$mist.render(player, yaw, tickDelta, matrices, vertexConsumers, light);
      ci.cancel();
    } else if (BatForm.isBat(player)) {
      nightborn$batForm.render(player, yaw, tickDelta, matrices, vertexConsumers, light);
      ci.cancel();
    } else if (PlayerClips.shown(player)) {
      nightborn$rig.render(player, yaw, tickDelta, matrices, vertexConsumers, light);
      ci.cancel();
    }
  }

  @Inject(method = "setModelPose", at = @At("TAIL"))
  private void nightborn$hideLostLimbs(
      final AbstractClientPlayerEntity player, final CallbackInfo ci) {
    LostLimbs.hideNotWhole(
        ((PlayerEntityRenderer) (Object) this).getModel(), Dismemberment.state(player));
  }

  @WrapOperation(
      method = "renderArm",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/model/ModelPart;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;II)V",
              ordinal = 0))
  private void nightborn$limbModelInFirstPerson(
      final ModelPart arm,
      final MatrixStack matrices,
      final VertexConsumer buffer,
      final int light,
      final int overlay,
      final Operation<Void> original,
      @Local(argsOnly = true) final VertexConsumerProvider vertexConsumers,
      @Local(argsOnly = true) final AbstractClientPlayerEntity player) {
    final BodyPart part =
        BodyPart.arm(arm == ((PlayerEntityRenderer) (Object) this).getModel().rightArm);
    final List<LimbPass> passes =
        FirstPersonArm.passes(WoundedRigs.silver(player), WoundedRigs.regrowing(player), part);
    if (!passes.isEmpty()) {
      passes.forEach(
          pass ->
              PlayerLimbFeature.draw(
                  matrices, vertexConsumers, player, pass, part, arm, light, overlay));
    } else {
      original.call(arm, matrices, buffer, light, overlay);
    }
  }
}
