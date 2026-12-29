package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.gun.WheellockItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class GunModel extends GeoModel<WheellockItem> {

  private final Identifier geo;
  private final Identifier animation;
  private final Identifier texture;

  public GunModel(final String name) {
    geo = Identifier.of(Nightborn.MOD_ID, "geo/item/" + name + ".geo.json");
    animation = Identifier.of(Nightborn.MOD_ID, "animations/item/" + name + ".animation.json");
    texture = Identifier.of(Nightborn.MOD_ID, "textures/entity/" + name + ".png");
  }

  @Override
  public Identifier getModelResource(final WheellockItem gun) {
    return geo;
  }

  @Override
  public Identifier getTextureResource(final WheellockItem gun) {
    return texture;
  }

  @Override
  public Identifier getAnimationResource(final WheellockItem gun) {
    return animation;
  }
}
