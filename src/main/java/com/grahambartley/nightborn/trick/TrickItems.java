package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.gear.SilverMaterial;
import java.util.function.Function;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public final class TrickItems {

  public static final int SAW_BLADE_DURABILITY = 250;
  public static final int SILVER_SAW_BLADE_DURABILITY = 180;
  public static final int ASHEN_SILVER_SAW_BLADE_DURABILITY = 500;

  public static final String SAW_BLADE_MODEL = "saw_blade";

  public static final Item SAW_BLADE =
      item(
          "saw_blade",
          settings ->
              new TrickWeaponItem(
                  ToolMaterials.IRON,
                  SAW_BLADE_MODEL,
                  settings.maxDamage(SAW_BLADE_DURABILITY).rarity(Rarity.UNCOMMON)));
  public static final Item SILVER_SAW_BLADE =
      item(
          "silver_saw_blade",
          settings ->
              new TrickWeaponItem(
                  SilverMaterial.SILVER,
                  SAW_BLADE_MODEL,
                  settings.maxDamage(SILVER_SAW_BLADE_DURABILITY).rarity(Rarity.UNCOMMON)));
  public static final Item ASHEN_SILVER_SAW_BLADE =
      item(
          "ashen_silver_saw_blade",
          settings ->
              new TrickWeaponItem(
                  SilverMaterial.SILVER,
                  SAW_BLADE_MODEL,
                  settings.maxDamage(ASHEN_SILVER_SAW_BLADE_DURABILITY).rarity(Rarity.RARE)));
  public static final int SAW_BLADE_SEAL = 0x8E1729;

  public static final Item SAW_BLADE_PATTERN =
      item(
          "saw_blade_pattern",
          settings -> new PatternItem(SAW_BLADE_SEAL, settings.rarity(Rarity.UNCOMMON)));

  private TrickItems() {}

  static void register() {
    ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
        .register(
            entries ->
                entries.addAfter(
                    GearItems.SILVER_SWORD, SAW_BLADE, SILVER_SAW_BLADE, ASHEN_SILVER_SAW_BLADE));
    ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS)
        .register(entries -> entries.add(SAW_BLADE_PATTERN));
  }

  private static Item item(final String name, final Function<Item.Settings, Item> factory) {
    return Registry.register(
        Registries.ITEM, Identifier.of(Nightborn.MOD_ID, name), factory.apply(new Item.Settings()));
  }
}
