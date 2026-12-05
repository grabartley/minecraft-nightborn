package com.grahambartley.nightborn.trick;

import net.minecraft.block.Block;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.tag.TagKey;

public record TrickMaterial(ToolMaterial base, int durability) implements ToolMaterial {

  @Override
  public int getDurability() {
    return durability;
  }

  @Override
  public float getMiningSpeedMultiplier() {
    return base.getMiningSpeedMultiplier();
  }

  @Override
  public float getAttackDamage() {
    return base.getAttackDamage();
  }

  @Override
  public TagKey<Block> getInverseTag() {
    return base.getInverseTag();
  }

  @Override
  public int getEnchantability() {
    return base.getEnchantability();
  }

  @Override
  public Ingredient getRepairIngredient() {
    return base.getRepairIngredient();
  }
}
