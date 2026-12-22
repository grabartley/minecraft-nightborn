package com.grahambartley.nightborn.testing;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.input.CraftingRecipeInput;

public final class ShippedRecipes {

  private static final Path RECIPES = Path.of("src/main/resources/data/nightborn/recipe");

  private ShippedRecipes() {}

  public static Recipe<?> load(final String name) throws IOException {
    return Recipe.CODEC
        .parse(
            JsonOps.INSTANCE,
            JsonParser.parseString(
                Files.readString(RECIPES.resolve(name + ".json"), StandardCharsets.UTF_8)))
        .getOrThrow();
  }

  public static ItemStack craft(final String name, final Item... grid) throws IOException {
    final List<ItemStack> stacks = Stream.of(grid).map(ItemStack::new).toList();
    final CraftingRecipeInput input = CraftingRecipeInput.create(3, 3, stacks);
    final CraftingRecipe recipe = (CraftingRecipe) load(name);
    return recipe.matches(input, null) ? recipe.craft(input, null) : ItemStack.EMPTY;
  }
}
