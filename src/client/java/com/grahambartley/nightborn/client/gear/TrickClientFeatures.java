package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.censer.CenserComponents;
import com.grahambartley.nightborn.render.HeldGeoItemRenderer;
import com.grahambartley.nightborn.render.HeldItemModels;
import com.grahambartley.nightborn.trick.PatternItem;
import com.grahambartley.nightborn.trick.TrickComponents;
import com.grahambartley.nightborn.trick.TrickEntities;
import com.grahambartley.nightborn.trick.TrickForm;
import com.grahambartley.nightborn.trick.TrickWeaponItem;
import java.util.Optional;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;

public final class TrickClientFeatures {

  static final Identifier LONG_PREDICATE = Identifier.of(Nightborn.MOD_ID, "trick_long");
  static final Identifier INCENSE_PREDICATE = Identifier.of(Nightborn.MOD_ID, "incense");

  private TrickClientFeatures() {}

  public static void register() {
    ChangeFormKey.register();
    EntityRendererRegistry.register(TrickEntities.CAST_CHAIN, CastChainRenderer::new);
    FormCooldown.register();
    for (final Item item : Registries.ITEM) {
      if (item instanceof TrickWeaponItem trick) {
        weapon(trick);
      } else if (item instanceof PatternItem pattern) {
        ColorProviderRegistry.ITEM.register(
            (stack, layer) -> layer == 1 ? ColorHelper.Argb.fullAlpha(pattern.seal()) : -1,
            pattern);
      }
    }
  }

  static float longForm(final TrickForm form) {
    return form == TrickForm.LONG ? 1.0F : 0.0F;
  }

  static float lit(final boolean burning) {
    return burning ? 1.0F : 0.0F;
  }

  static Identifier glowmask(final Identifier item) {
    return item.withPath(path -> "textures/entity/" + path + "_glowmask.png");
  }

  private static void weapon(final TrickWeaponItem trick) {
    final Identifier id = Registries.ITEM.getId(trick);
    final Identifier glow = glowmask(id);
    BuiltinItemRendererRegistry.INSTANCE.register(
        trick,
        new HeldGeoItemRenderer<>(() -> new TrickWeaponModel(trick.model()))
            .glowing(
                stack -> CenserComponents.burning(stack) ? Optional.of(glow) : Optional.empty()));
    HeldItemModels.register(trick, id.withPath(path -> "item/" + path + "_in_hand"));
    ModelPredicateProviderRegistry.register(
        trick,
        LONG_PREDICATE,
        (stack, world, entity, seed) -> longForm(TrickComponents.form(stack)));
    ModelPredicateProviderRegistry.register(
        trick,
        INCENSE_PREDICATE,
        (stack, world, entity, seed) -> lit(CenserComponents.burning(stack)));
  }
}
