package com.grahambartley.nightborn.client.wound;

import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.render.PlayerRigModel;
import java.util.Set;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;

public final class PlayerWoundFeature
    extends FeatureRenderer<
        AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

  public PlayerWoundFeature(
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
    final Set<BodyPart> missing = WoundedRigs.missing(player);
    if (missing.isEmpty() || player.isInvisible()) {
      return;
    }
    final SkinTextures skin = player.getSkinTextures();
    final Identifier geo = PlayerRigModel.geo(skin.model() == SkinTextures.Model.SLIM);
    final BakedGeoModel model = GeckoLibCache.getBakedModels().get(geo);
    if (model == null) {
      return;
    }
    final RigBody body = RigBodies.of(geo);
    final int overlay = LivingEntityRenderer.getOverlay(player, 0.0F);
    final RenderLayer skinLayer = RenderLayer.getEntityTranslucent(skin.texture());
    for (final BodyPart part : missing) {
      body.part(part)
          .flatMap(RigPart::stump)
          .flatMap(model::getBone)
          .ifPresent(
              stump -> {
                matrices.push();
                anchor(matrices, part);
                GeoCubes.draw(
                    matrices, stump, vertexConsumers.getBuffer(skinLayer), light, overlay, -1);
                matrices.pop();
              });
    }
    WoundedRigs.looks(player)
        .forEach(
            (look, parts) -> {
              final RenderLayer layer = RenderLayer.getEntityCutoutNoCull(look.texture());
              for (final BodyPart part : parts) {
                body.part(part)
                    .flatMap(rig -> model.getBone(rig.wound()))
                    .ifPresent(
                        wound -> {
                          matrices.push();
                          anchor(matrices, part);
                          GeoCubes.draw(
                              matrices,
                              wound,
                              vertexConsumers.getBuffer(layer),
                              light,
                              overlay,
                              -1);
                          matrices.pop();
                        });
              }
            });
  }

  private void anchor(final MatrixStack matrices, final BodyPart part) {
    final PlayerEntityModel<AbstractClientPlayerEntity> model = getContextModel();
    final ModelPart leg =
        switch (part) {
          case RIGHT_LEG -> model.rightLeg;
          case LEFT_LEG -> model.leftLeg;
          default -> null;
        };
    if (leg == null) {
      VanillaRigSpace.onPart(matrices, model.body);
    } else {
      VanillaRigSpace.besidePart(matrices, leg);
    }
  }
}
