package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.gear.HandCrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;

public class HandCrossbowModel extends GeoModel<HandCrossbowItem> {

  static final Identifier GEO = Identifier.of(Nightborn.MOD_ID, "geo/item/hand_crossbow.geo.json");
  static final Identifier ANIMATION =
      Identifier.of(Nightborn.MOD_ID, "animations/item/hand_crossbow.animation.json");
  static final Identifier TEXTURE =
      Identifier.of(Nightborn.MOD_ID, "textures/entity/hand_crossbow.png");

  static final String BOLT = "bolt";
  static final String STRING_DRAWN = "string_drawn";
  static final String STRING_REST = "string_rest";

  @Override
  public Identifier getModelResource(final HandCrossbowItem crossbow) {
    return GEO;
  }

  @Override
  public Identifier getTextureResource(final HandCrossbowItem crossbow) {
    return TEXTURE;
  }

  @Override
  public Identifier getAnimationResource(final HandCrossbowItem crossbow) {
    return ANIMATION;
  }

  @Override
  public void setCustomAnimations(
      final HandCrossbowItem crossbow,
      final long instanceId,
      final AnimationState<HandCrossbowItem> animationState) {
    final ItemStack stack = animationState.getData(DataTickets.ITEMSTACK);
    final boolean loaded = stack != null && HandCrossbowItem.loaded(stack);
    show(BOLT, loaded);
    show(STRING_DRAWN, loaded);
    show(STRING_REST, !loaded);
  }

  private void show(final String name, final boolean shown) {
    final GeoBone bone = getAnimationProcessor().getBone(name);
    if (bone != null) {
      bone.setHidden(!shown);
    }
  }
}
