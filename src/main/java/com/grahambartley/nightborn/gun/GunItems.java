package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.trick.PatternItem;
import java.util.function.Function;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public final class GunItems {

  public static final Item WHEELLOCK_PISTOL =
      item(
          "wheellock_pistol",
          settings ->
              new PistolItem(
                  settings
                      .maxCount(1)
                      .maxDamage(PistolItem.DURABILITY)
                      .component(GunComponents.STATE, GunState.EMPTY)));
  public static final Item MUSKETOON =
      item(
          "musketoon",
          settings ->
              new MusketoonItem(
                  settings
                      .maxCount(1)
                      .maxDamage(MusketoonItem.DURABILITY)
                      .rarity(Rarity.UNCOMMON)
                      .component(GunComponents.STATE, GunState.EMPTY)));
  public static final Item IRON_BALL = item("iron_ball", Item::new);
  public static final Item SILVER_BALL = item("silver_ball", Item::new);
  public static final Item GUNLOCK = item("gunlock", Item::new);
  public static final Item PISTOL_BARREL = item("pistol_barrel", Item::new);
  public static final Item IRON_SHOT = item("iron_shot", Item::new);
  public static final Item SILVER_SHOT = item("silver_shot", Item::new);
  public static final Item MUSKETOON_BARREL = item("musketoon_barrel", Item::new);
  public static final int MUSKETOON_SEAL = 0x4F6F52;
  public static final Item MUSKETOON_PATTERN =
      item(
          "musketoon_pattern",
          settings -> new PatternItem(MUSKETOON_SEAL, settings.rarity(Rarity.UNCOMMON)));
  public static final Item CLEANING_KIT =
      item(
          "cleaning_kit",
          settings -> new CleaningKitItem(settings.maxDamage(CleaningKitItem.USES)));

  private GunItems() {}

  public static void register() {
    ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
        .register(
            entries -> {
              entries.addAfter(GearItems.HAND_CROSSBOW, WHEELLOCK_PISTOL);
              entries.addAfter(WHEELLOCK_PISTOL, IRON_BALL, SILVER_BALL, MUSKETOON);
              entries.addAfter(MUSKETOON, IRON_SHOT, SILVER_SHOT);
            });
    ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS)
        .register(entries -> entries.addAfter(Items.BRUSH, CLEANING_KIT));
    ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS)
        .register(
            entries -> {
              entries.addAfter(Items.FLINT, GUNLOCK, PISTOL_BARREL, MUSKETOON_BARREL);
              entries.add(MUSKETOON_PATTERN);
            });
  }

  private static Item item(final String name, final Function<Item.Settings, Item> factory) {
    return Registry.register(
        Registries.ITEM, Identifier.of(Nightborn.MOD_ID, name), factory.apply(new Item.Settings()));
  }
}
