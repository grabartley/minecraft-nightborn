package com.grahambartley.nightborn.mixin;

import com.grahambartley.nightborn.trick.CountedSmithingRecipe;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.SmithingRecipe;
import net.minecraft.screen.ForgingScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SmithingScreenHandler;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SmithingScreenHandler.class)
abstract class SmithingScreenHandlerMixin extends ForgingScreenHandler {

  @Shadow @Nullable private RecipeEntry<SmithingRecipe> currentRecipe;

  SmithingScreenHandlerMixin(
      final ScreenHandlerType<?> type,
      final int syncId,
      final PlayerInventory playerInventory,
      final ScreenHandlerContext context) {
    super(type, syncId, playerInventory, context);
  }

  @Inject(method = "onTakeOutput", at = @At("HEAD"))
  private void nightborn$takeEveryCountedAddition(
      final PlayerEntity player, final ItemStack stack, final CallbackInfo ci) {
    if (currentRecipe != null && currentRecipe.value() instanceof CountedSmithingRecipe counted) {
      input
          .getStack(SmithingScreenHandler.MATERIAL_ID)
          .decrement(CountedSmithingRecipe.extraTaken(counted.additionCount()));
    }
  }
}
