package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.eldest.EldestSpoils;
import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.trick.TrickComponents;
import com.grahambartley.nightborn.trick.TrickForm;
import com.grahambartley.nightborn.trick.TrickItems;
import com.grahambartley.nightborn.trick.TrickStamp;
import com.grahambartley.nightborn.ward.BurningHands;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.SmithingScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public class SilverChainGameTest implements FabricGameTest {

  static final String ARENA = "nightborn:vampire_arena";
  static final int START = 5;

  private static void hold(final LivingEntity holder, final TrickForm form) {
    final ItemStack chain = new ItemStack(TrickItems.SILVER_CHAIN);
    chain.set(TrickComponents.FORM, form);
    TrickStamp.stamp(chain, holder.getRegistryManager());
    holder.equipStack(EquipmentSlot.MAINHAND, chain);
    chain.applyAttributeModifiers(
        EquipmentSlot.MAINHAND,
        (attribute, modifier) -> {
          if (holder.getAttributes().hasAttribute(attribute)) {
            holder.getAttributeInstance(attribute).overwritePersistentModifier(modifier);
          }
        });
  }

  private static SmithingScreenHandler table(
      final TestContext context, final ServerPlayerEntity player) {
    return new SmithingScreenHandler(
        0,
        player.getInventory(),
        ScreenHandlerContext.create(context.getWorld(), context.getAbsolutePos(BlockPos.ORIGIN)));
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void eachFormCarriesItsOwnNumbers(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    final double[] plainReach = {0.0};
    context.runAtTick(
        START,
        () -> {
          plainReach[0] =
              player.getAttributeValue(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE);
          hold(player, TrickForm.SHORT);
          context.assertEquals(
              player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE),
              5.0,
              "the coiled chain deals 5");
          context.assertTrue(
              Math.abs(player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_SPEED) - 20.0 / 16)
                  < 1.0E-6,
              "the coiled chain lashes every 16 ticks");
          context.assertTrue(
              Math.abs(
                      player.getAttributeValue(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE)
                          - plainReach[0]
                          - 1.5)
                  < 1.0E-6,
              "the coiled chain reaches 1.5 further");
          hold(player, TrickForm.LONG);
          context.assertEquals(
              player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE),
              2.0,
              "the loose chain's cast deals 2");
          context.assertTrue(
              TrickComponents.casts(player.getMainHandStack()), "the loose chain casts");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void smithingTakesOnePatternOneChainAndFourIngots(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    context.runAtTick(
        START,
        () -> {
          final SmithingScreenHandler table = table(context, player);
          table
              .getSlot(SmithingScreenHandler.TEMPLATE_ID)
              .setStack(new ItemStack(TrickItems.SILVER_CHAIN_PATTERN, 2));
          table.getSlot(SmithingScreenHandler.EQUIPMENT_ID).setStack(new ItemStack(Items.CHAIN, 3));
          table
              .getSlot(SmithingScreenHandler.MATERIAL_ID)
              .setStack(new ItemStack(GearItems.SILVER_INGOT, 6));
          table.updateResult();
          final ItemStack made = table.getSlot(SmithingScreenHandler.OUTPUT_ID).getStack().copy();
          context.assertTrue(made.isOf(TrickItems.SILVER_CHAIN), "the table makes a silver chain");
          context.assertEquals(made.getCount(), 1, "one chain is made");
          table.getSlot(SmithingScreenHandler.OUTPUT_ID).onTakeItem(player, made);
          context.assertEquals(
              table.getSlot(SmithingScreenHandler.TEMPLATE_ID).getStack().getCount(),
              1,
              "one pattern is used");
          context.assertEquals(
              table.getSlot(SmithingScreenHandler.EQUIPMENT_ID).getStack().getCount(),
              2,
              "one chain is used");
          context.assertEquals(
              table.getSlot(SmithingScreenHandler.MATERIAL_ID).getStack().getCount(),
              2,
              "four ingots are used");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void ashTurnsTheChainAshenAndKeepsItsFormAndWear(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    context.runAtTick(
        START,
        () -> {
          final SmithingScreenHandler table = table(context, player);
          final ItemStack chain = new ItemStack(TrickItems.SILVER_CHAIN);
          chain.set(TrickComponents.FORM, TrickForm.LONG);
          chain.setDamage(TrickItems.SILVER_CHAIN_DURABILITY / 2);
          table.getSlot(SmithingScreenHandler.EQUIPMENT_ID).setStack(chain);
          table
              .getSlot(SmithingScreenHandler.MATERIAL_ID)
              .setStack(new ItemStack(EldestSpoils.ASH, 3));
          table.updateResult();
          final ItemStack made = table.getSlot(SmithingScreenHandler.OUTPUT_ID).getStack().copy();
          context.assertTrue(made.isOf(TrickItems.ASHEN_SILVER_CHAIN), "ash makes it ashen");
          context.assertTrue(
              TrickComponents.form(made) == TrickForm.LONG, "the grade keeps the form");
          context.assertEquals(
              made.getDamage(),
              TrickItems.ASHEN_SILVER_CHAIN_DURABILITY / 2,
              "the grade keeps the share of wear");
          table.getSlot(SmithingScreenHandler.OUTPUT_ID).onTakeItem(player, made);
          context.assertEquals(
              table.getSlot(SmithingScreenHandler.MATERIAL_ID).getStack().getCount(),
              2,
              "one ash is used");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aChainPatternCopiesIntoExactlyTwo(final TestContext context) {
    context.runAtTick(
        START,
        () -> {
          final ItemStack silver = new ItemStack(GearItems.SILVER_INGOT);
          final CraftingRecipeInput grid =
              CraftingRecipeInput.create(
                  3,
                  3,
                  List.of(
                      silver,
                      silver,
                      silver,
                      silver,
                      new ItemStack(TrickItems.SILVER_CHAIN_PATTERN),
                      silver,
                      silver,
                      new ItemStack(Items.IRON_BLOCK),
                      silver));
          final ItemStack made =
              context
                  .getWorld()
                  .getRecipeManager()
                  .getFirstMatch(RecipeType.CRAFTING, grid, context.getWorld())
                  .map(
                      recipe -> recipe.value().craft(grid, context.getWorld().getRegistryManager()))
                  .orElse(ItemStack.EMPTY);
          context.assertTrue(
              made.isOf(TrickItems.SILVER_CHAIN_PATTERN), "the grid copies the pattern");
          context.assertEquals(made.getCount(), 2, "a copy gives two");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aVampireHoldingEitherGradeIsBurned(final TestContext context) {
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, new BlockPos(4, 2, 4));
    vampire.setAiDisabled(true);
    context.runAtTick(
        START,
        () -> {
          vampire.equipStack(EquipmentSlot.MAINHAND, new ItemStack(TrickItems.SILVER_CHAIN));
          context.assertTrue(BurningHands.burnsHands(vampire), "the silver chain burns");
          vampire.equipStack(EquipmentSlot.MAINHAND, new ItemStack(TrickItems.ASHEN_SILVER_CHAIN));
          context.assertTrue(BurningHands.burnsHands(vampire), "the ashen chain burns");
          context.complete();
        });
  }
}
