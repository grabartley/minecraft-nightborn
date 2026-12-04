package com.grahambartley.nightborn.mixin.client;

import com.grahambartley.nightborn.render.HeldItemModels;
import com.grahambartley.nightborn.render.SheenLayers;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemRenderer.class)
abstract class ItemRendererMixin {

  @ModifyVariable(
      method =
          "renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;IILnet/minecraft/client/render/model/BakedModel;)V",
      at = @At("HEAD"),
      argsOnly = true)
  private BakedModel nightborn$heldModel(
      final BakedModel model,
      @Local(argsOnly = true) final ItemStack stack,
      @Local(argsOnly = true) final ModelTransformationMode mode) {
    return HeldItemModels.modelFor(stack, mode, model);
  }

  @ModifyVariable(
      method =
          "renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;IILnet/minecraft/client/render/model/BakedModel;)V",
      at = @At("STORE"))
  private VertexConsumer nightborn$sheen(
      final VertexConsumer consumer,
      @Local(argsOnly = true) final ItemStack stack,
      @Local(argsOnly = true) final VertexConsumerProvider provider,
      @Local final RenderLayer layer) {
    return SheenLayers.item(consumer, stack, provider, layer);
  }
}
