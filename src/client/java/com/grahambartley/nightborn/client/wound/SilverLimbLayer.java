package com.grahambartley.nightborn.client.wound;

import com.grahambartley.nightborn.dismember.BodyPart;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public final class SilverLimbLayer<T extends GeoAnimatable> extends GeoRenderLayer<T> {

  private final Supplier<LivingEntity> body;

  public SilverLimbLayer(final GeoRenderer<T> renderer, final Supplier<LivingEntity> body) {
    super(renderer);
    this.body = body;
  }

  @Override
  public void render(
      final MatrixStack poseStack,
      final T animatable,
      final BakedGeoModel bakedModel,
      final RenderLayer renderType,
      final VertexConsumerProvider bufferSource,
      final VertexConsumer buffer,
      final float partialTick,
      final int packedLight,
      final int packedOverlay) {
    final LivingEntity entity = body.get();
    if (entity == null || entity.isInvisible()) {
      return;
    }
    final Set<BodyPart> parts = WoundedRigs.replaced(entity);
    if (parts.isEmpty()) {
      return;
    }
    final RenderLayer layer = SilverLimbModel.layer();
    WoundedRigs.inSilverPass(
        parts,
        () ->
            getRenderer()
                .reRender(
                    bakedModel,
                    poseStack,
                    bufferSource,
                    animatable,
                    layer,
                    bufferSource.getBuffer(layer),
                    partialTick,
                    packedLight,
                    packedOverlay,
                    -1));
  }
}
