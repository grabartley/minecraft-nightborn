package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.censer.CenserFlailItem;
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

  public static final int SILVER_CHAIN_DURABILITY = 180;
  public static final int ASHEN_SILVER_CHAIN_DURABILITY = 500;

  public static final int BOAR_SPEAR_DURABILITY = 250;
  public static final int SILVER_BOAR_SPEAR_DURABILITY = 180;
  public static final int ASHEN_SILVER_BOAR_SPEAR_DURABILITY = 500;

  public static final int CENSER_FLAIL_DURABILITY = 250;
  public static final int SILVER_CENSER_FLAIL_DURABILITY = 180;
  public static final int ASHEN_SILVER_CENSER_FLAIL_DURABILITY = 500;

  public static final String SAW_BLADE_MODEL = "saw_blade";
  public static final String SILVER_CHAIN_MODEL = "silver_chain";
  public static final String BOAR_SPEAR_MODEL = "boar_spear";
  public static final String CENSER_FLAIL_MODEL = "censer_flail";

  public static final Item SAW_BLADE =
      item(
          "saw_blade",
          settings ->
              new TrickWeaponItem(
                  new TrickMaterial(ToolMaterials.IRON, SAW_BLADE_DURABILITY),
                  SAW_BLADE_MODEL,
                  settings.rarity(Rarity.UNCOMMON)));
  public static final Item SILVER_SAW_BLADE =
      item(
          "silver_saw_blade",
          settings ->
              new TrickWeaponItem(
                  new TrickMaterial(SilverMaterial.SILVER, SILVER_SAW_BLADE_DURABILITY),
                  SAW_BLADE_MODEL,
                  settings.rarity(Rarity.UNCOMMON)));
  public static final Item ASHEN_SILVER_SAW_BLADE =
      item(
          "ashen_silver_saw_blade",
          settings ->
              new TrickWeaponItem(
                  new TrickMaterial(SilverMaterial.SILVER, ASHEN_SILVER_SAW_BLADE_DURABILITY),
                  SAW_BLADE_MODEL,
                  settings.rarity(Rarity.RARE)));
  public static final Item SILVER_CHAIN =
      item(
          "silver_chain",
          settings ->
              new TrickWeaponItem(
                  new TrickMaterial(SilverMaterial.SILVER, SILVER_CHAIN_DURABILITY),
                  SILVER_CHAIN_MODEL,
                  settings.rarity(Rarity.UNCOMMON)));
  public static final Item ASHEN_SILVER_CHAIN =
      item(
          "ashen_silver_chain",
          settings ->
              new TrickWeaponItem(
                  new TrickMaterial(SilverMaterial.SILVER, ASHEN_SILVER_CHAIN_DURABILITY),
                  SILVER_CHAIN_MODEL,
                  settings.rarity(Rarity.RARE)));
  public static final Item BOAR_SPEAR =
      item(
          "boar_spear",
          settings ->
              new TrickWeaponItem(
                  new TrickMaterial(ToolMaterials.IRON, BOAR_SPEAR_DURABILITY),
                  BOAR_SPEAR_MODEL,
                  settings.rarity(Rarity.UNCOMMON)));
  public static final Item SILVER_BOAR_SPEAR =
      item(
          "silver_boar_spear",
          settings ->
              new TrickWeaponItem(
                  new TrickMaterial(SilverMaterial.SILVER, SILVER_BOAR_SPEAR_DURABILITY),
                  BOAR_SPEAR_MODEL,
                  settings.rarity(Rarity.UNCOMMON)));
  public static final Item ASHEN_SILVER_BOAR_SPEAR =
      item(
          "ashen_silver_boar_spear",
          settings ->
              new TrickWeaponItem(
                  new TrickMaterial(SilverMaterial.SILVER, ASHEN_SILVER_BOAR_SPEAR_DURABILITY),
                  BOAR_SPEAR_MODEL,
                  settings.rarity(Rarity.RARE)));
  public static final Item CENSER_FLAIL =
      item(
          "censer_flail",
          settings ->
              new CenserFlailItem(
                  new TrickMaterial(ToolMaterials.IRON, CENSER_FLAIL_DURABILITY),
                  CENSER_FLAIL_MODEL,
                  settings.rarity(Rarity.UNCOMMON)));
  public static final Item SILVER_CENSER_FLAIL =
      item(
          "silver_censer_flail",
          settings ->
              new CenserFlailItem(
                  new TrickMaterial(SilverMaterial.SILVER, SILVER_CENSER_FLAIL_DURABILITY),
                  CENSER_FLAIL_MODEL,
                  settings.rarity(Rarity.UNCOMMON)));
  public static final Item ASHEN_SILVER_CENSER_FLAIL =
      item(
          "ashen_silver_censer_flail",
          settings ->
              new CenserFlailItem(
                  new TrickMaterial(SilverMaterial.SILVER, ASHEN_SILVER_CENSER_FLAIL_DURABILITY),
                  CENSER_FLAIL_MODEL,
                  settings.rarity(Rarity.RARE)));
  public static final int SAW_BLADE_SEAL = 0x8E1729;
  public static final int SILVER_CHAIN_SEAL = 0x2F4A6B;
  public static final int BOAR_SPEAR_SEAL = 0x2E5B3A;
  public static final int CENSER_FLAIL_SEAL = 0x9A6A1E;

  public static final Item SAW_BLADE_PATTERN =
      item(
          "saw_blade_pattern",
          settings -> new PatternItem(SAW_BLADE_SEAL, settings.rarity(Rarity.UNCOMMON)));
  public static final Item SILVER_CHAIN_PATTERN =
      item(
          "silver_chain_pattern",
          settings -> new PatternItem(SILVER_CHAIN_SEAL, settings.rarity(Rarity.UNCOMMON)));
  public static final Item BOAR_SPEAR_PATTERN =
      item(
          "boar_spear_pattern",
          settings -> new PatternItem(BOAR_SPEAR_SEAL, settings.rarity(Rarity.UNCOMMON)));
  public static final Item CENSER_FLAIL_PATTERN =
      item(
          "censer_flail_pattern",
          settings -> new PatternItem(CENSER_FLAIL_SEAL, settings.rarity(Rarity.UNCOMMON)));

  private TrickItems() {}

  static void register() {
    ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
        .register(
            entries ->
                entries.addAfter(
                    GearItems.SILVER_SWORD,
                    SAW_BLADE,
                    SILVER_SAW_BLADE,
                    ASHEN_SILVER_SAW_BLADE,
                    SILVER_CHAIN,
                    ASHEN_SILVER_CHAIN,
                    BOAR_SPEAR,
                    SILVER_BOAR_SPEAR,
                    ASHEN_SILVER_BOAR_SPEAR,
                    CENSER_FLAIL,
                    SILVER_CENSER_FLAIL,
                    ASHEN_SILVER_CENSER_FLAIL));
    ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS)
        .register(
            entries -> {
              entries.add(SAW_BLADE_PATTERN);
              entries.add(SILVER_CHAIN_PATTERN);
              entries.add(BOAR_SPEAR_PATTERN);
              entries.add(CENSER_FLAIL_PATTERN);
            });
  }

  private static Item item(final String name, final Function<Item.Settings, Item> factory) {
    return Registry.register(
        Registries.ITEM, Identifier.of(Nightborn.MOD_ID, name), factory.apply(new Item.Settings()));
  }
}
