package com.grahambartley.nightborn.render;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public final class HeldItemModels {

  static final Set<ModelTransformationMode> FLAT =
      Set.of(
          ModelTransformationMode.GUI,
          ModelTransformationMode.GROUND,
          ModelTransformationMode.FIXED);

  private static final Map<Item, Identifier> IN_HAND = new HashMap<>();

  private HeldItemModels() {}

  public static void register(final Item item, final Identifier inHand) {
    IN_HAND.put(item, inHand);
    ModelLoadingPlugin.register(context -> context.addModels(inHand));
  }

  public static BakedModel modelFor(
      final ItemStack stack, final ModelTransformationMode mode, final BakedModel model) {
    final Identifier inHand = IN_HAND.get(stack.getItem());
    if (inHand == null || !drawsInHand(mode)) {
      return model;
    }
    return MinecraftClient.getInstance().getBakedModelManager().getModel(inHand);
  }

  static boolean drawsInHand(final ModelTransformationMode mode) {
    return !FLAT.contains(mode);
  }
}
