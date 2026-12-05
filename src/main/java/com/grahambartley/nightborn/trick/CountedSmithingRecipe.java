package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.Nightborn;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.item.v1.EnchantingContext;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SmithingRecipe;
import net.minecraft.recipe.input.SmithingRecipeInput;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public record CountedSmithingRecipe(
    Ingredient template, Ingredient base, Ingredient addition, int additionCount, ItemStack result)
    implements SmithingRecipe {

  public static final int MOST_ADDITIONS = 64;

  public static final RecipeSerializer<CountedSmithingRecipe> SERIALIZER =
      Registry.register(
          Registries.RECIPE_SERIALIZER,
          Identifier.of(Nightborn.MOD_ID, "counted_smithing"),
          new Serializer());

  static void register() {}

  @Override
  public boolean matches(final SmithingRecipeInput input, final World world) {
    return testTemplate(input.template())
        && testBase(input.base())
        && testAddition(input.addition())
        && enough(input.addition().getCount(), additionCount);
  }

  public static boolean enough(final int held, final int needed) {
    return held >= needed;
  }

  public static int extraTaken(final int needed) {
    return Math.max(0, needed - 1);
  }

  @Override
  public ItemStack craft(
      final SmithingRecipeInput input, final RegistryWrapper.WrapperLookup lookup) {
    final ItemStack base = input.base();
    final ItemStack made = base.copyComponentsToNewStack(result.getItem(), result.getCount());
    made.applyUnvalidatedChanges(result.getComponentChanges());
    EnchantmentHelper.apply(
        made,
        enchantments ->
            enchantments.remove(
                entry -> !made.canBeEnchantedWith(entry, EnchantingContext.ACCEPTABLE)));
    if (base.isDamageable() && made.isDamageable()) {
      made.set(
          DataComponentTypes.DAMAGE,
          DurabilityShare.carry(base.getDamage(), base.getMaxDamage(), made.getMaxDamage()));
    }
    return made;
  }

  @Override
  public ItemStack getResult(final RegistryWrapper.WrapperLookup lookup) {
    return result;
  }

  @Override
  public boolean testTemplate(final ItemStack stack) {
    return template.test(stack);
  }

  @Override
  public boolean testBase(final ItemStack stack) {
    return base.test(stack);
  }

  @Override
  public boolean testAddition(final ItemStack stack) {
    return addition.test(stack);
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return SERIALIZER;
  }

  public static final class Serializer implements RecipeSerializer<CountedSmithingRecipe> {

    private static final MapCodec<CountedSmithingRecipe> CODEC =
        RecordCodecBuilder.mapCodec(
            instance ->
                instance
                    .group(
                        Ingredient.ALLOW_EMPTY_CODEC
                            .fieldOf("template")
                            .forGetter(CountedSmithingRecipe::template),
                        Ingredient.DISALLOW_EMPTY_CODEC
                            .fieldOf("base")
                            .forGetter(CountedSmithingRecipe::base),
                        Ingredient.DISALLOW_EMPTY_CODEC
                            .fieldOf("addition")
                            .forGetter(CountedSmithingRecipe::addition),
                        Codec.intRange(1, MOST_ADDITIONS)
                            .optionalFieldOf("addition_count", 1)
                            .forGetter(CountedSmithingRecipe::additionCount),
                        ItemStack.VALIDATED_CODEC
                            .fieldOf("result")
                            .forGetter(CountedSmithingRecipe::result))
                    .apply(instance, CountedSmithingRecipe::new));

    private static final PacketCodec<RegistryByteBuf, CountedSmithingRecipe> PACKET_CODEC =
        PacketCodec.tuple(
            Ingredient.PACKET_CODEC,
            CountedSmithingRecipe::template,
            Ingredient.PACKET_CODEC,
            CountedSmithingRecipe::base,
            Ingredient.PACKET_CODEC,
            CountedSmithingRecipe::addition,
            PacketCodecs.VAR_INT,
            CountedSmithingRecipe::additionCount,
            ItemStack.PACKET_CODEC,
            CountedSmithingRecipe::result,
            CountedSmithingRecipe::new);

    @Override
    public MapCodec<CountedSmithingRecipe> codec() {
      return CODEC;
    }

    @Override
    public PacketCodec<RegistryByteBuf, CountedSmithingRecipe> packetCodec() {
      return PACKET_CODEC;
    }
  }
}
