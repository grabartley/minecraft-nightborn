package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.Nightborn;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public final class GunTags {

  public static final TagKey<Item> GUNS = tag("guns");
  public static final TagKey<Item> PISTOL_ROUNDS = tag("pistol_rounds");
  public static final TagKey<Item> MUSKETOON_ROUNDS = tag("musketoon_rounds");

  private GunTags() {}

  private static TagKey<Item> tag(final String path) {
    return TagKey.of(RegistryKeys.ITEM, Identifier.of(Nightborn.MOD_ID, path));
  }
}
