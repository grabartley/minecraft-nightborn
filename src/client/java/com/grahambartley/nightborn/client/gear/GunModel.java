package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.gun.GeoGunItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class GunModel extends GeoModel<GeoGunItem> {

  private final Identifier geo;
  private final Identifier animation;
  private final Identifier texture;

  public GunModel(final String name) {
    geo = Identifier.of(Nightborn.MOD_ID, "geo/item/" + name + ".geo.json");
    animation = Identifier.of(Nightborn.MOD_ID, "animations/item/" + name + ".animation.json");
    texture = Identifier.of(Nightborn.MOD_ID, "textures/entity/" + name + ".png");
  }

  @Override
  public Identifier getModelResource(final GeoGunItem gun) {
    return geo;
  }

  @Override
  public Identifier getTextureResource(final GeoGunItem gun) {
    return texture;
  }

  @Override
  public Identifier getAnimationResource(final GeoGunItem gun) {
    return animation;
  }
}
