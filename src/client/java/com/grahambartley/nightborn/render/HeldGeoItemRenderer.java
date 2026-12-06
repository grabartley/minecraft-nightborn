package com.grahambartley.nightborn.render;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class HeldGeoItemRenderer<T extends Item & GeoItem>
    implements BuiltinItemRendererRegistry.DynamicItemRenderer {

  private static final float CENTRE_LIFT = 0.51F;

  private final Supplier<GeoModel<T>> model;
  private final Optional<Function<ItemStack, Identifier>> texture;
  private final Optional<Function<ItemStack, Optional<Identifier>>> glow;
  private Drawn<T> drawn;

  public HeldGeoItemRenderer(final Supplier<GeoModel<T>> model) {
    this(model, Optional.empty());
  }

  public HeldGeoItemRenderer(
      final Supplier<GeoModel<T>> model, final Function<ItemStack, Identifier> texture) {
    this(model, Optional.of(texture));
  }

  private HeldGeoItemRenderer(
      final Supplier<GeoModel<T>> model, final Optional<Function<ItemStack, Identifier>> texture) {
    this(model, texture, Optional.empty());
  }

  private HeldGeoItemRenderer(
      final Supplier<GeoModel<T>> model,
      final Optional<Function<ItemStack, Identifier>> texture,
      final Optional<Function<ItemStack, Optional<Identifier>>> glow) {
    this.model = model;
    this.texture = texture;
    this.glow = glow;
  }

  public HeldGeoItemRenderer<T> glowing(final Function<ItemStack, Optional<Identifier>> glow) {
    return new HeldGeoItemRenderer<>(model, texture, Optional.of(glow));
  }

  @Override
  public void render(
      final ItemStack stack,
      final ModelTransformationMode mode,
      final MatrixStack matrices,
      final VertexConsumerProvider vertexConsumers,
      final int light,
      final int overlay) {
    if (drawn == null) {
      drawn = new Drawn<>(model.get(), texture, glow);
    }
    drawn.render(stack, mode, matrices, vertexConsumers, light, overlay);
  }

  private static final class Drawn<T extends Item & GeoItem> extends GeoItemRenderer<T> {

    private final Optional<Function<ItemStack, Identifier>> texture;

    Drawn(
        final GeoModel<T> model,
        final Optional<Function<ItemStack, Identifier>> texture,
        final Optional<Function<ItemStack, Optional<Identifier>>> glow) {
      super(model);
      this.texture = texture;
      glow.ifPresent(lit -> addRenderLayer(new ItemGlowLayer<>(this, lit)));
    }

    @Override
    public Identifier getTextureLocation(final T animatable) {
      return texture
          .map(chosen -> chosen.apply(currentItemStack))
          .orElseGet(() -> super.getTextureLocation(animatable));
    }

    @Override
    public void preRender(
        final MatrixStack poseStack,
        final T animatable,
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
        poseStack.translate(0.0F, -CENTRE_LIFT, 0.0F);
      }
    }
  }
}
