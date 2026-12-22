package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.testing.ShippedRecipes;
import java.io.IOException;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class TrickItemsTest {

  static Stream<Arguments> spears() {
    return Stream.of(
        Arguments.of(TrickItems.BOAR_SPEAR, "boar_spear", Rarity.UNCOMMON),
        Arguments.of(TrickItems.SILVER_BOAR_SPEAR, "silver_boar_spear", Rarity.UNCOMMON),
        Arguments.of(TrickItems.ASHEN_SILVER_BOAR_SPEAR, "ashen_silver_boar_spear", Rarity.RARE),
        Arguments.of(TrickItems.BOAR_SPEAR_PATTERN, "boar_spear_pattern", Rarity.UNCOMMON));
  }

  @ParameterizedTest(name = "{1}")
  @MethodSource("spears")
  @DisplayName("each spear grade and its pattern is its own item, and only the ashen one is rare")
  void registered(final Item item, final String id, final Rarity rarity) {
    assertEquals(Identifier.of("nightborn", id), Registries.ITEM.getId(item));
    assertEquals(rarity, item.getComponents().get(DataComponentTypes.RARITY));
  }

  @Test
  @DisplayName("every pattern carries a seal of its own")
  void sealsDiffer() {
    assertEquals(
        3,
        Set.of(TrickItems.SAW_BLADE_SEAL, TrickItems.SILVER_CHAIN_SEAL, TrickItems.BOAR_SPEAR_SEAL)
            .size());
  }

  static Stream<Item> patterns() {
    return Stream.of(
        TrickItems.BOAR_SPEAR_PATTERN,
        TrickItems.SAW_BLADE_PATTERN,
        TrickItems.CENSER_FLAIL_PATTERN,
        TrickItems.SILVER_CHAIN_PATTERN);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("patterns")
  @DisplayName("seven silver ingots and an iron block copy a pattern into two")
  void patternCopies(final Item pattern) throws IOException {
    final Item silver = GearItems.SILVER_INGOT;
    final ItemStack copied =
        ShippedRecipes.craft(
            Registries.ITEM.getId(pattern).getPath(),
            silver,
            silver,
            silver,
            silver,
            pattern,
            silver,
            silver,
            Items.IRON_BLOCK,
            silver);
    assertTrue(ItemStack.areEqual(new ItemStack(pattern, 2), copied));
  }
}
