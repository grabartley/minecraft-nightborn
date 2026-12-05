package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.gun.PistolItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class PistolModel extends GeoModel<PistolItem> {

  static final Identifier GEO =
      Identifier.of(Nightborn.MOD_ID, "geo/item/wheellock_pistol.geo.json");
  static final Identifier ANIMATION =
      Identifier.of(Nightborn.MOD_ID, "animations/item/wheellock_pistol.animation.json");
  static final Identifier TEXTURE =
      Identifier.of(Nightborn.MOD_ID, "textures/entity/wheellock_pistol.png");

  @Override
  public Identifier getModelResource(final PistolItem pistol) {
    return GEO;
  }

  @Override
  public Identifier getTextureResource(final PistolItem pistol) {
    return TEXTURE;
  }

  @Override
  public Identifier getAnimationResource(final PistolItem pistol) {
    return ANIMATION;
  }
}
