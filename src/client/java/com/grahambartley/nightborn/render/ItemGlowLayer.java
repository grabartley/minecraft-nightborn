package com.grahambartley.nightborn.render;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public final class ItemGlowLayer<T extends Item & GeoItem> extends GeoRenderLayer<T> {

  private final GeoItemRenderer<T> item;
  private final Function<ItemStack, Optional<Identifier>> glow;

  public ItemGlowLayer(
      final GeoItemRenderer<T> renderer, final Function<ItemStack, Optional<Identifier>> glow) {
    super(renderer);
    this.item = renderer;
    this.glow = glow;
  }

  @Override
  public void render(
      final MatrixStack poseStack,
      final T animatable,
      final BakedGeoModel bakedModel,
      @Nullable final RenderLayer renderType,
      final VertexConsumerProvider bufferSource,
      @Nullable final VertexConsumer buffer,
      final float partialTick,
      final int packedLight,
      final int packedOverlay) {
    final ItemStack stack = item.getCurrentItemStack();
    if (stack == null) {
      return;
    }
    glow.apply(stack)
        .ifPresent(
            texture -> {
              final RenderLayer lit = RenderLayer.getEyes(texture);
              getRenderer()
                  .reRender(
                      bakedModel,
                      poseStack,
                      bufferSource,
                      animatable,
                      lit,
                      bufferSource.getBuffer(lit),
                      partialTick,
                      LightmapTextureManager.MAX_LIGHT_COORDINATE,
                      packedOverlay,
                      0xFFFFFFFF);
            });
  }
}
