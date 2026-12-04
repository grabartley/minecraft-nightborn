package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.gear.HuntingKnifeItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class HuntingKnifeModel extends GeoModel<HuntingKnifeItem> {

  static final Identifier GEO = Identifier.of(Nightborn.MOD_ID, "geo/item/hunting_knife.geo.json");
  static final Identifier ANIMATION =
      Identifier.of(Nightborn.MOD_ID, "animations/item/hunting_knife.animation.json");
  static final Identifier TEXTURE =
      Identifier.of(Nightborn.MOD_ID, "textures/entity/hunting_knife.png");

  @Override
  public Identifier getModelResource(final HuntingKnifeItem knife) {
    return GEO;
  }

  @Override
  public Identifier getTextureResource(final HuntingKnifeItem knife) {
    return TEXTURE;
  }

  @Override
  public Identifier getAnimationResource(final HuntingKnifeItem knife) {
    return ANIMATION;
  }
}
