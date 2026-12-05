package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.blood.BloodAttachment;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.Wounds;
import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.hold.HoldKind;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.mixin.MeleeAttackGoalAccessor;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.trick.FormChanges;
import com.grahambartley.nightborn.trick.TrickComponents;
import com.grahambartley.nightborn.trick.TrickForm;
import com.grahambartley.nightborn.trick.TrickItems;
import com.grahambartley.nightborn.trick.TrickStamp;
import com.grahambartley.nightborn.ward.BurningHands;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtElement;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.SmithingScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public class TrickWeaponGameTest implements FabricGameTest {

  static final String ARENA = "nightborn:vampire_arena";
  static final int START = 5;
  static final int CHANGE_TICKS = 6;
  static final int HELD_TICKS = 100;
  static final int PULSE_TICKS = 60;

  private static ItemStack arm(final LivingEntity fighter, final Item item) {
    final ItemStack weapon = new ItemStack(item);
    TrickStamp.stamp(weapon, fighter.getRegistryManager());
    fighter.equipStack(EquipmentSlot.MAINHAND, weapon);
    reapply(fighter, weapon);
    return weapon;
  }

  private static void reapply(final LivingEntity fighter, final ItemStack weapon) {
    weapon.applyAttributeModifiers(
        EquipmentSlot.MAINHAND,
        (attribute, modifier) -> {
          if (fighter.getAttributes().hasAttribute(attribute)) {
            fighter.getAttributeInstance(attribute).overwritePersistentModifier(modifier);
          }
        });
  }

  private static VampireEntity vampire(final TestContext context, final BlockPos at) {
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, at);
    vampire.setAiDisabled(true);
    vampire.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).setBaseValue(0.0);
    return vampire;
  }

  private static HunterEntity hunter(final TestContext context, final BlockPos at) {
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, at);
    hunter.setAiDisabled(true);
    TestHunters.unskilled(context, hunter);
    return hunter;
  }

  @GameTest(templateName = ARENA, tickLimit = START + CHANGE_TICKS + 5)
  public void eachFormSetsItsOwnDamageSpeedAndReach(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    final double[] plainReach = {0.0};
    final ItemStack[] held = {ItemStack.EMPTY};
    context.runAtTick(
        START - 1,
        () -> {
          plainReach[0] =
              player.getAttributeValue(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE);
          held[0] = arm(player, TrickItems.SAW_BLADE);
        });
    context.runAtTick(
        START,
        () -> {
          context.assertEquals(
              player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE),
              5.0,
              "the short form deals 5");
          context.assertTrue(
              Math.abs(player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_SPEED) - 20.0 / 12)
                  < 1.0E-6,
              "the short form strikes every 12 ticks");
          context.assertEquals(
              player.getAttributeValue(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE),
              plainReach[0],
              "the short form adds no reach");
          FormChanges.press(player);
        });
    context.runAtTick(
        START + CHANGE_TICKS + 1,
        () -> {
          context.assertTrue(TrickComponents.form(held[0]) == TrickForm.LONG, "the saw opened");
          reapply(player, held[0]);
          context.assertEquals(
              player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE),
              7.0,
              "the long form deals 7");
          context.assertTrue(
              Math.abs(player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_SPEED) - 1.0)
                  < 1.0E-6,
              "the long form strikes every 20 ticks");
          context.assertTrue(
              Math.abs(
                      player.getAttributeValue(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE)
                          - (plainReach[0] + 1.5))
                  < 1.0E-6,
              "the long form adds 1.5 reach");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + CHANGE_TICKS + 5)
  public void twoPlayersChangingInTheSameTickBothChange(final TestContext context) {
    final ServerPlayerEntity first = context.createMockCreativeServerPlayerInWorld();
    final ServerPlayerEntity second = context.createMockCreativeServerPlayerInWorld();
    final ItemStack one = arm(first, TrickItems.SAW_BLADE);
    final ItemStack other = arm(second, TrickItems.SILVER_SAW_BLADE);
    context.runAtTick(
        START,
        () -> {
          FormChanges.press(first);
          FormChanges.press(second);
          context.assertTrue(
              TrickComponents.form(one) == TrickForm.SHORT, "no form changes before 6 ticks");
        });
    context.runAtTick(
        START + CHANGE_TICKS + 1,
        () -> {
          context.assertTrue(TrickComponents.form(one) == TrickForm.LONG, "the first changed");
          context.assertTrue(TrickComponents.form(other) == TrickForm.LONG, "the second changed");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aStoredSawKeepsItsForm(final TestContext context) {
    final ItemStack saw = new ItemStack(TrickItems.SAW_BLADE);
    saw.set(TrickComponents.FORM, TrickForm.LONG);
    context.runAtTick(
        START,
        () -> {
          final NbtElement saved = saw.encode(context.getWorld().getRegistryManager());
          final ItemStack loaded =
              ItemStack.fromNbt(context.getWorld().getRegistryManager(), saved).orElseThrow();
          context.assertTrue(
              TrickComponents.form(loaded) == TrickForm.LONG, "the long form survives storing");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + CHANGE_TICKS + 5)
  public void aHunterTakesTheNewFormsPaceOnceAfterAChange(final TestContext context) {
    final HunterEntity hunter = hunter(context, new BlockPos(3, 2, 4));
    arm(hunter, TrickItems.SAW_BLADE);
    final MeleeAttackGoal melee =
        hunter.goalSelector.getGoals().stream()
            .map(PrioritizedGoal::getGoal)
            .filter(MeleeAttackGoal.class::isInstance)
            .map(MeleeAttackGoal.class::cast)
            .findFirst()
            .orElseThrow();
    final MeleeAttackGoalAccessor pace = (MeleeAttackGoalAccessor) melee;
    context.runAtTick(START, () -> FormChanges.press(hunter));
    context.runAtTick(
        START + CHANGE_TICKS + 2,
        () -> {
          context.assertEquals(
              TrickComponents.form(hunter.getMainHandStack()), TrickForm.LONG, "the saw opened");
          pace.nightborn$setCooldown(0);
          melee.tick();
          context.assertTrue(
              pace.nightborn$cooldown() > 15 && pace.nightborn$cooldown() <= 20,
              "the long form's 20 ticks, less the few since the change: "
                  + pace.nightborn$cooldown());
          pace.nightborn$setCooldown(0);
          melee.tick();
          context.assertEquals(pace.nightborn$cooldown(), 0, "the pace is set only once");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + CHANGE_TICKS + 5)
  public void aChangeJustAfterALandedBlowStrikesTheSameVampire(final TestContext context) {
    final HunterEntity hunter = hunter(context, new BlockPos(3, 2, 4));
    final VampireEntity vampire = vampire(context, new BlockPos(4, 2, 4));
    final ItemStack saw = arm(hunter, TrickItems.SAW_BLADE);
    final float[] afterBlow = {0.0F};
    final int[] wornAfterBlow = {0};
    context.runAtTick(
        START,
        () -> {
          vampire.setHealth(vampire.getMaxHealth());
          hunter.tryAttack(vampire);
          vampire.timeUntilRegen = 0;
          afterBlow[0] = vampire.getHealth();
          wornAfterBlow[0] = saw.getDamage();
          FormChanges.press(hunter);
        });
    context.runAtTick(
        START + CHANGE_TICKS + 2,
        () -> {
          context.assertTrue(
              vampire.getHealth() < afterBlow[0],
              "the change struck: " + vampire.getHealth() + " after " + afterBlow[0]);
          context.assertEquals(saw.getDamage(), wornAfterBlow[0] + 2, "a strike wears the saw");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + CHANGE_TICKS + 5)
  public void aChangeWithNoLandedBlowStrikesNothing(final TestContext context) {
    final HunterEntity hunter = hunter(context, new BlockPos(3, 2, 4));
    final VampireEntity vampire = vampire(context, new BlockPos(4, 2, 4));
    arm(hunter, TrickItems.SAW_BLADE);
    context.runAtTick(
        START,
        () -> {
          vampire.setHealth(vampire.getMaxHealth());
          FormChanges.press(hunter);
        });
    context.runAtTick(
        START + CHANGE_TICKS + 2,
        () -> {
          context.assertEquals(vampire.getHealth(), vampire.getMaxHealth(), "nothing was struck");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + PULSE_TICKS + 10)
  public void threeSawBlowsOpenAWoundThatDrainsBlood(final TestContext context) {
    final HunterEntity hunter = hunter(context, new BlockPos(3, 2, 4));
    final VampireEntity vampire = vampire(context, new BlockPos(4, 2, 4));
    arm(hunter, TrickItems.SAW_BLADE);
    final int[] bloodAtWound = {0};
    context.runAtTick(
        START,
        () -> {
          BloodAttachment.set(vampire, 10);
          for (int blow = 0; blow < 3; blow++) {
            vampire.setHealth(vampire.getMaxHealth());
            vampire.timeUntilRegen = 0;
            hunter.tryAttack(vampire);
          }
          context.assertTrue(Wounds.bleeding(vampire), "three blows opened a wound");
          context.assertTrue(
              Dismemberment.state(vampire).missingParts().isEmpty(), "no limb was lost");
          bloodAtWound[0] = BloodAttachment.get(vampire);
        });
    context.runAtTick(
        START + PULSE_TICKS + 2,
        () -> {
          context.assertTrue(
              BloodAttachment.get(vampire) < bloodAtWound[0], "the wound drained blood");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aWindowBlowOpensAWoundAtOnce(final TestContext context) {
    final HunterEntity hunter = hunter(context, new BlockPos(3, 2, 4));
    final VampireEntity vampire = vampire(context, new BlockPos(4, 2, 4));
    arm(hunter, TrickItems.SAW_BLADE);
    context.runAtTick(
        START,
        () -> {
          vampire.setHealth(vampire.getMaxHealth());
          Holds.hold(hunter, vampire, HoldKind.STAGGER, HELD_TICKS);
          hunter.tryAttack(vampire);
          context.assertTrue(Wounds.bleeding(vampire), "one window blow opened a wound");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void smithingTakesOnePatternAndThreeIngots(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    context.runAtTick(
        START,
        () -> {
          final SmithingScreenHandler table =
              new SmithingScreenHandler(
                  0,
                  player.getInventory(),
                  ScreenHandlerContext.create(
                      context.getWorld(), context.getAbsolutePos(BlockPos.ORIGIN)));
          table
              .getSlot(SmithingScreenHandler.TEMPLATE_ID)
              .setStack(new ItemStack(TrickItems.SAW_BLADE_PATTERN, 2));
          table.getSlot(SmithingScreenHandler.EQUIPMENT_ID).setStack(new ItemStack(Items.IRON_AXE));
          table
              .getSlot(SmithingScreenHandler.MATERIAL_ID)
              .setStack(new ItemStack(Items.IRON_INGOT, 5));
          table.updateResult();
          final ItemStack made = table.getSlot(SmithingScreenHandler.OUTPUT_ID).getStack().copy();
          context.assertTrue(made.isOf(TrickItems.SAW_BLADE), "the table makes a saw-blade");
          table.getSlot(SmithingScreenHandler.OUTPUT_ID).onTakeItem(player, made);
          context.assertEquals(
              table.getSlot(SmithingScreenHandler.TEMPLATE_ID).getStack().getCount(),
              1,
              "one pattern is used");
          context.assertEquals(
              table.getSlot(SmithingScreenHandler.MATERIAL_ID).getStack().getCount(),
              2,
              "three ingots are used");
          context.assertTrue(
              table.getSlot(SmithingScreenHandler.EQUIPMENT_ID).getStack().isEmpty(),
              "the axe is used");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aSmithedSawKeepsOnlyTheEnchantmentsItCanTake(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    context.runAtTick(
        START,
        () -> {
          final Registry<Enchantment> enchantments =
              context.getWorld().getRegistryManager().get(RegistryKeys.ENCHANTMENT);
          final ItemStack axe = new ItemStack(Items.IRON_AXE);
          axe.addEnchantment(enchantments.entryOf(Enchantments.SHARPNESS), 2);
          axe.addEnchantment(enchantments.entryOf(Enchantments.SMITE), 3);
          axe.addEnchantment(enchantments.entryOf(Enchantments.EFFICIENCY), 4);
          axe.addEnchantment(enchantments.entryOf(Enchantments.UNBREAKING), 1);
          final SmithingScreenHandler table =
              new SmithingScreenHandler(
                  0,
                  player.getInventory(),
                  ScreenHandlerContext.create(
                      context.getWorld(), context.getAbsolutePos(BlockPos.ORIGIN)));
          table
              .getSlot(SmithingScreenHandler.TEMPLATE_ID)
              .setStack(new ItemStack(TrickItems.SAW_BLADE_PATTERN));
          table.getSlot(SmithingScreenHandler.EQUIPMENT_ID).setStack(axe);
          table
              .getSlot(SmithingScreenHandler.MATERIAL_ID)
              .setStack(new ItemStack(Items.IRON_INGOT, 3));
          table.updateResult();
          final ItemStack made = table.getSlot(SmithingScreenHandler.OUTPUT_ID).getStack();
          context.assertEquals(
              made.getEnchantments().getLevel(enchantments.entryOf(Enchantments.SHARPNESS)),
              2,
              "Sharpness carries over");
          context.assertEquals(
              made.getEnchantments().getLevel(enchantments.entryOf(Enchantments.UNBREAKING)),
              1,
              "Unbreaking carries over");
          context.assertEquals(
              made.getEnchantments().getLevel(enchantments.entryOf(Enchantments.SMITE)),
              0,
              "Smite never sits on a trick weapon");
          context.assertEquals(
              made.getEnchantments().getLevel(enchantments.entryOf(Enchantments.EFFICIENCY)),
              0,
              "a tool's Efficiency is dropped");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aGradeTakesOneIngotAndKeepsTheForm(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    context.runAtTick(
        START,
        () -> {
          final SmithingScreenHandler table =
              new SmithingScreenHandler(
                  0,
                  player.getInventory(),
                  ScreenHandlerContext.create(
                      context.getWorld(), context.getAbsolutePos(BlockPos.ORIGIN)));
          final ItemStack saw = new ItemStack(TrickItems.SAW_BLADE);
          saw.set(TrickComponents.FORM, TrickForm.LONG);
          saw.setDamage(TrickItems.SAW_BLADE_DURABILITY / 2);
          table.getSlot(SmithingScreenHandler.EQUIPMENT_ID).setStack(saw);
          table
              .getSlot(SmithingScreenHandler.MATERIAL_ID)
              .setStack(new ItemStack(GearItems.SILVER_INGOT, 3));
          table.updateResult();
          final ItemStack made = table.getSlot(SmithingScreenHandler.OUTPUT_ID).getStack().copy();
          context.assertTrue(made.isOf(TrickItems.SILVER_SAW_BLADE), "silver edges the saw");
          context.assertTrue(
              TrickComponents.form(made) == TrickForm.LONG, "the grade keeps the form");
          context.assertEquals(
              made.getDamage(),
              TrickItems.SILVER_SAW_BLADE_DURABILITY / 2,
              "the grade keeps the share of wear");
          table.getSlot(SmithingScreenHandler.OUTPUT_ID).onTakeItem(player, made);
          context.assertEquals(
              table.getSlot(SmithingScreenHandler.MATERIAL_ID).getStack().getCount(),
              2,
              "one silver ingot is used");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aPatternCopiesIntoExactlyTwo(final TestContext context) {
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
                      new ItemStack(TrickItems.SAW_BLADE_PATTERN),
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
              made.isOf(TrickItems.SAW_BLADE_PATTERN), "the grid copies the pattern");
          context.assertEquals(made.getCount(), 2, "a copy gives two");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aVampireIsWeakenedHoldingSilverEdgesAndNotIron(final TestContext context) {
    final VampireEntity vampire = vampire(context, new BlockPos(4, 2, 4));
    context.runAtTick(
        START,
        () -> {
          vampire.equipStack(EquipmentSlot.MAINHAND, new ItemStack(TrickItems.SAW_BLADE));
          context.assertFalse(BurningHands.burnsHands(vampire), "iron does not burn");
          vampire.equipStack(EquipmentSlot.MAINHAND, new ItemStack(TrickItems.SILVER_SAW_BLADE));
          context.assertTrue(BurningHands.burnsHands(vampire), "silver edges burn");
          vampire.equipStack(
              EquipmentSlot.MAINHAND, new ItemStack(TrickItems.ASHEN_SILVER_SAW_BLADE));
          context.assertTrue(BurningHands.burnsHands(vampire), "ashen silver burns");
          context.complete();
        });
  }
}
