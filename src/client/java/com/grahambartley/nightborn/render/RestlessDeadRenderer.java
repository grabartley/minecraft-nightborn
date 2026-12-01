package com.grahambartley.nightborn.render;

import com.grahambartley.nightborn.client.wound.WoundedRigs;
import com.grahambartley.nightborn.occult.RestlessDeadEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class RestlessDeadRenderer extends GeoEntityRenderer<RestlessDeadEntity> {

  static final float SHADOW_RADIUS = 0.5F;

  public RestlessDeadRenderer(final EntityRendererFactory.Context context) {
    super(context, new RestlessDeadModel());
    this.shadowRadius = SHADOW_RADIUS;
  }

  @Override
  public void renderRecursively(
      final MatrixStack poseStack,
      final RestlessDeadEntity animatable,
      final GeoBone bone,
      final RenderLayer renderType,
      final VertexConsumerProvider bufferSource,
      final VertexConsumer buffer,
      final boolean isReRender,
      final float partialTick,
      final int packedLight,
      final int packedOverlay,
      final int colour) {
    if (WoundedRigs.draw(animatable, getGeoModel().getModelResource(animatable), bone).descends()) {
      super.renderRecursively(
          poseStack,
          animatable,
          bone,
          renderType,
          bufferSource,
          buffer,
          isReRender,
          partialTick,
          packedLight,
          packedOverlay,
          colour);
    }
  }

  @Override
  public void renderCubesOfBone(
      final MatrixStack poseStack,
      final GeoBone bone,
      final VertexConsumer buffer,
      final int packedLight,
      final int packedOverlay,
      final int colour) {
    if (WoundedRigs.drawsCubes(
        getAnimatable(), getGeoModel().getModelResource(getAnimatable()), bone)) {
      super.renderCubesOfBone(poseStack, bone, buffer, packedLight, packedOverlay, colour);
    }
  }
}
