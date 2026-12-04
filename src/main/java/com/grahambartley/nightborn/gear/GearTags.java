package com.grahambartley.nightborn.gear;

import com.grahambartley.nightborn.Nightborn;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public final class GearTags {

  public static final TagKey<Item> REVERSE_GRIP = tag("reverse_grip");
  public static final TagKey<Item> SLASH_GRIP = tag("slash_grip");
  public static final TagKey<Item> ANTI_VAMPIRE = tag("anti_vampire");
  public static final TagKey<Item> TWO_HANDED = tag("two_handed");

  private GearTags() {}

  private static TagKey<Item> tag(final String path) {
    return TagKey.of(RegistryKeys.ITEM, Identifier.of(Nightborn.MOD_ID, path));
  }
}
