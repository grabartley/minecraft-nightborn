package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.trick.TrickWeaponItem;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class TrickWeaponModel extends GeoModel<TrickWeaponItem> {

  private final Identifier geo;
  private final Identifier animation;

  public TrickWeaponModel(final String model) {
    this.geo = Identifier.of(Nightborn.MOD_ID, "geo/item/" + model + ".geo.json");
    this.animation =
        Identifier.of(Nightborn.MOD_ID, "animations/item/" + model + ".animation.json");
  }

  static Identifier texture(final Identifier item) {
    return item.withPath(path -> "textures/entity/" + path + ".png");
  }

  @Override
  public Identifier getModelResource(final TrickWeaponItem weapon) {
    return geo;
  }

  @Override
  public Identifier getTextureResource(final TrickWeaponItem weapon) {
    return texture(Registries.ITEM.getId(weapon));
  }

  @Override
  public Identifier getAnimationResource(final TrickWeaponItem weapon) {
    return animation;
  }
}
