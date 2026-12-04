package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.gear.HuntingKnifeItem;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class HuntingKnifeRenderer implements BuiltinItemRendererRegistry.DynamicItemRenderer {

  private Drawn drawn;

  @Override
  public void render(
      final ItemStack stack,
      final ModelTransformationMode mode,
      final MatrixStack matrices,
      final VertexConsumerProvider vertexConsumers,
      final int light,
      final int overlay) {
    if (drawn == null) {
      drawn = new Drawn();
    }
    drawn.render(stack, mode, matrices, vertexConsumers, light, overlay);
  }

  private static final class Drawn extends GeoItemRenderer<HuntingKnifeItem> {

    Drawn() {
      super(new HuntingKnifeModel());
    }

    @Override
    public void preRender(
        final MatrixStack poseStack,
        final HuntingKnifeItem animatable,
        final BakedGeoModel model,
        final VertexConsumerProvider bufferSource,
        final VertexConsumer buffer,
        final boolean isReRender,
        final float partialTick,
        final int packedLight,
        final int packedOverlay,
        final int colour) {
      super.preRender(
          poseStack,
          animatable,
          model,
          bufferSource,
          buffer,
          isReRender,
          partialTick,
          packedLight,
          packedOverlay,
          colour);
      if (!isReRender) {
        poseStack.translate(0.0F, -0.51F, 0.0F);
      }
    }
  }
}
