package com.grahambartley.nightborn.render;

import java.util.function.Predicate;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public final class ItemGlowLayer<T extends Item & GeoItem> extends AutoGlowingGeoLayer<T> {

  private final GeoItemRenderer<T> item;
  private final Predicate<ItemStack> lit;

  public ItemGlowLayer(final GeoItemRenderer<T> renderer, final Predicate<ItemStack> lit) {
    super(renderer);
    this.item = renderer;
    this.lit = lit;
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
    if (stack != null && lit.test(stack)) {
      super.render(
          poseStack,
          animatable,
          bakedModel,
          renderType,
          bufferSource,
          buffer,
          partialTick,
          packedLight,
          packedOverlay);
    }
  }
}
