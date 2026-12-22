package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.censer.CenserComponents;
import com.grahambartley.nightborn.censer.Incense;
import com.grahambartley.nightborn.eldest.EldestSpoils;
import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.gun.GunItems;
import com.grahambartley.nightborn.testing.ShippedRecipes;
import java.io.IOException;
import java.util.stream.Stream;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.input.SmithingRecipeInput;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class CountedSmithingRecipeTest {

  @ParameterizedTest(name = "holding {0}, needing {1}: {2}")
  @CsvSource({"3, 3, true", "5, 3, true", "2, 3, false", "1, 1, true", "0, 1, false"})
  @DisplayName("the table shows a result only when the addition slot holds enough")
  void enough(final int held, final int needed, final boolean enough) {
    assertEquals(enough, CountedSmithingRecipe.enough(held, needed));
  }

  @ParameterizedTest(name = "needing {0}: {1} more than the table takes")
  @CsvSource({"1, 0", "3, 2", "8, 7"})
  @DisplayName("taking the result takes the rest of the additions the table does not")
  void extraTaken(final int needed, final int extra) {
    assertEquals(extra, CountedSmithingRecipe.extraTaken(needed));
  }

  static Stream<Arguments> shippedWeapons() {
    return Stream.of(
        Arguments.of(
            "boar_spear",
            TrickItems.BOAR_SPEAR_PATTERN,
            Items.IRON_SWORD,
            Items.IRON_INGOT,
            3,
            TrickItems.BOAR_SPEAR),
        Arguments.of(
            "saw_blade",
            TrickItems.SAW_BLADE_PATTERN,
            Items.IRON_AXE,
            Items.IRON_INGOT,
            3,
            TrickItems.SAW_BLADE),
        Arguments.of(
            "censer_flail",
            TrickItems.CENSER_FLAIL_PATTERN,
            Items.LANTERN,
            Items.GOLD_INGOT,
            3,
            TrickItems.CENSER_FLAIL),
        Arguments.of(
            "silver_chain",
            TrickItems.SILVER_CHAIN_PATTERN,
            Items.CHAIN,
            GearItems.SILVER_INGOT,
            4,
            TrickItems.SILVER_CHAIN),
        Arguments.of(
            "musketoon",
            GunItems.MUSKETOON_PATTERN,
            GunItems.GUNLOCK,
            GunItems.MUSKETOON_BARREL,
            1,
            GunItems.MUSKETOON));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("shippedWeapons")
  @DisplayName("each weapon is made from its pattern, its base and its count of additions")
  void shippedWeapon(
      final String name,
      final Item pattern,
      final Item base,
      final Item addition,
      final int count,
      final Item made)
      throws IOException {
    final CountedSmithingRecipe recipe = (CountedSmithingRecipe) ShippedRecipes.load(name);
    assertEquals(count, recipe.additionCount());
    final SmithingRecipeInput input = input(pattern, new ItemStack(base), addition, count);
    assertTrue(recipe.matches(input, null));
    assertTrue(ItemStack.areEqual(new ItemStack(made), recipe.craft(input, null)));
    assertFalse(recipe.matches(input(pattern, new ItemStack(base), addition, count - 1), null));
    assertFalse(recipe.matches(input(Items.AIR, new ItemStack(base), addition, count), null));
  }

  static Stream<Arguments> shippedGrades() {
    return Stream.of(
        Arguments.of(
            "silver_boar_spear",
            TrickItems.BOAR_SPEAR,
            GearItems.SILVER_INGOT,
            TrickItems.SILVER_BOAR_SPEAR),
        Arguments.of(
            "ashen_silver_boar_spear",
            TrickItems.SILVER_BOAR_SPEAR,
            EldestSpoils.ASH,
            TrickItems.ASHEN_SILVER_BOAR_SPEAR),
        Arguments.of(
            "silver_saw_blade",
            TrickItems.SAW_BLADE,
            GearItems.SILVER_INGOT,
            TrickItems.SILVER_SAW_BLADE),
        Arguments.of(
            "ashen_silver_saw_blade",
            TrickItems.SILVER_SAW_BLADE,
            EldestSpoils.ASH,
            TrickItems.ASHEN_SILVER_SAW_BLADE),
        Arguments.of(
            "silver_censer_flail",
            TrickItems.CENSER_FLAIL,
            GearItems.SILVER_INGOT,
            TrickItems.SILVER_CENSER_FLAIL),
        Arguments.of(
            "ashen_silver_censer_flail",
            TrickItems.SILVER_CENSER_FLAIL,
            EldestSpoils.ASH,
            TrickItems.ASHEN_SILVER_CENSER_FLAIL),
        Arguments.of(
            "ashen_silver_chain",
            TrickItems.SILVER_CHAIN,
            EldestSpoils.ASH,
            TrickItems.ASHEN_SILVER_CHAIN));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("shippedGrades")
  @DisplayName("each grade takes one addition and keeps the form, the incense and half the wear")
  void shippedGrade(final String name, final Item base, final Item addition, final Item made)
      throws IOException {
    final CountedSmithingRecipe recipe = (CountedSmithingRecipe) ShippedRecipes.load(name);
    assertEquals(1, recipe.additionCount());
    final ItemStack held = new ItemStack(base);
    held.set(TrickComponents.FORM, TrickForm.LONG);
    held.set(CenserComponents.INCENSE, new Incense(30, 60));
    held.setDamage(held.getMaxDamage() / 2);
    final SmithingRecipeInput input = input(Items.AIR, held, addition, 1);
    assertTrue(recipe.matches(input, null));
    final ItemStack graded = recipe.craft(input, null);
    assertEquals(made, graded.getItem());
    assertEquals(TrickForm.LONG, TrickComponents.form(graded));
    assertEquals(new Incense(30, 60), CenserComponents.incense(graded));
    assertEquals(graded.getMaxDamage() / 2, graded.getDamage());
  }

  private static SmithingRecipeInput input(
      final Item template, final ItemStack base, final Item addition, final int count) {
    return new SmithingRecipeInput(new ItemStack(template), base, new ItemStack(addition, count));
  }
}
