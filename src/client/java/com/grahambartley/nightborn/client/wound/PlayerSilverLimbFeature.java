package com.grahambartley.nightborn.client.wound;

import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.render.PlayerRigModel;
import java.util.Set;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.client.util.math.MatrixStack;

public final class PlayerSilverLimbFeature
    extends FeatureRenderer<
        AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

  public PlayerSilverLimbFeature(
      final FeatureRendererContext<
              AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>>
          context) {
    super(context);
  }

  @Override
  public void render(
      final MatrixStack matrices,
      final VertexConsumerProvider vertexConsumers,
      final int light,
      final AbstractClientPlayerEntity player,
      final float limbAngle,
      final float limbDistance,
      final float tickDelta,
      final float animationProgress,
      final float headYaw,
      final float headPitch) {
    final Set<BodyPart> replaced = WoundedRigs.replaced(player);
    if (replaced.isEmpty() || player.isInvisible()) {
      return;
    }
    final VertexConsumer buffer = vertexConsumers.getBuffer(SilverLimbModel.layer());
    final int overlay = LivingEntityRenderer.getOverlay(player, 0.0F);
    for (final BodyPart part : replaced) {
      draw(matrices, buffer, player, part, limb(part), light, overlay);
    }
  }

  public static void draw(
      final MatrixStack matrices,
      final VertexConsumer buffer,
      final AbstractClientPlayerEntity player,
      final BodyPart part,
      final ModelPart limb,
      final int light,
      final int overlay) {
    final boolean slim = player.getSkinTextures().model() == SkinTextures.Model.SLIM;
    RigBodies.of(PlayerRigModel.geo(slim))
        .part(part)
        .flatMap(rig -> SilverLimbModel.bone(rig.silverBone(part)))
        .ifPresent(
            silver -> {
              matrices.push();
              VanillaRigSpace.onPart(matrices, limb);
              SilverLimbModel.draw(matrices, silver, buffer, light, overlay);
              matrices.pop();
            });
  }

  private ModelPart limb(final BodyPart part) {
    final PlayerEntityModel<AbstractClientPlayerEntity> model = getContextModel();
    return switch (part) {
      case RIGHT_ARM -> model.rightArm;
      case LEFT_ARM -> model.leftArm;
      case RIGHT_LEG -> model.rightLeg;
      case LEFT_LEG -> model.leftLeg;
      case HEAD -> model.head;
    };
  }
}
