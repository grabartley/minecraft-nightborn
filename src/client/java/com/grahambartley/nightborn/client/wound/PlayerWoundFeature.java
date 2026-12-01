package com.grahambartley.nightborn.client.wound;

import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.render.PlayerRigModel;
import java.util.Set;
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
import software.bernie.geckolib.cache.object.GeoBone;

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
              stump -> drawAt(matrices, vertexConsumers, skinLayer, part, stump, light, overlay));
    }
    WoundedRigs.looks(player)
        .forEach(
            (look, parts) -> {
              final RenderLayer layer = RenderLayer.getEntityCutoutNoCull(look.texture());
              parts.forEach(
                  part ->
                      body.part(part)
                          .flatMap(rig -> model.getBone(rig.wound()))
                          .ifPresent(
                              wound ->
                                  drawAt(
                                      matrices,
                                      vertexConsumers,
                                      layer,
                                      part,
                                      wound,
                                      light,
                                      overlay)));
            });
  }

  private void drawAt(
      final MatrixStack matrices,
      final VertexConsumerProvider vertexConsumers,
      final RenderLayer layer,
      final BodyPart part,
      final GeoBone bone,
      final int light,
      final int overlay) {
    matrices.push();
    anchor(matrices, part);
    GeoCubes.draw(matrices, bone, vertexConsumers.getBuffer(layer), light, overlay, -1);
    matrices.pop();
  }

  private void anchor(final MatrixStack matrices, final BodyPart part) {
    final PlayerEntityModel<AbstractClientPlayerEntity> model = getContextModel();
    switch (VanillaAnchor.of(part)) {
      case BODY -> VanillaRigSpace.onPart(matrices, model.body);
      case RIGHT_LEG -> VanillaRigSpace.besidePart(matrices, model.rightLeg);
      case LEFT_LEG -> VanillaRigSpace.besidePart(matrices, model.leftLeg);
    }
  }
}
