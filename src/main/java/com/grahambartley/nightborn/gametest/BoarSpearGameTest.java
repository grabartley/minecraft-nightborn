package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.eldest.EldestSpoils;
import com.grahambartley.nightborn.faction.FeudScale;
import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.guild.GuildData;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.GuildOffer;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.skill.PouncePower;
import com.grahambartley.nightborn.skill.Pounces;
import com.grahambartley.nightborn.slayer.Charges;
import com.grahambartley.nightborn.trick.Braces;
import com.grahambartley.nightborn.trick.FormChanges;
import com.grahambartley.nightborn.trick.TrickComponents;
import com.grahambartley.nightborn.trick.TrickForm;
import com.grahambartley.nightborn.trick.TrickItems;
import com.grahambartley.nightborn.trick.TrickStamp;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.SmithingScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class BoarSpearGameTest implements FabricGameTest {

  static final String ARENA = "nightborn:vampire_arena";
  static final int START = 5;
  static final int CHANGE_TICKS = 6;
  static final int REST_TICKS = 80;
  static final int STAGGER_TICKS = 50;
  static final float BRACE_DAMAGE = 7.0F;
  static final float VAMPIRE_DAMAGE = 2.0F;
  static final BlockPos HOLDER = new BlockPos(3, 2, 2);
  static final BlockPos IN_FRONT = new BlockPos(3, 2, 4);
  static final BlockPos BEHIND = new BlockPos(3, 2, 0);

  private static ItemStack arm(final LivingEntity fighter, final Item item, final TrickForm form) {
    final ItemStack weapon = new ItemStack(item);
    weapon.set(TrickComponents.FORM, form);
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

  private static ServerPlayerEntity braced(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    final Vec3d at = context.getAbsolute(Vec3d.ofBottomCenter(HOLDER));
    player.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
    player.setHeadYaw(0.0F);
    arm(player, TrickItems.BOAR_SPEAR, TrickForm.LONG);
    return player;
  }

  private static VampireEntity charger(
      final TestContext context, final BlockPos at, final LivingEntity holder) {
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, at);
    vampire.setAiDisabled(true);
    vampire.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).setBaseValue(0.0);
    vampire.setTarget(holder);
    return vampire;
  }

  private static void charge(final VampireEntity vampire, final Vec3d velocity) {
    Charges.start(vampire);
    vampire.setVelocity(velocity);
  }

  private static float expected(final LivingEntity holder, final VampireEntity vampire) {
    final DamageSource source =
        holder instanceof PlayerEntity player
            ? holder.getDamageSources().playerAttack(player)
            : holder.getDamageSources().mobAttack(holder);
    return FeudScale.scale(vampire, source, BRACE_DAMAGE + VAMPIRE_DAMAGE);
  }

  private static void assertHurt(
      final TestContext context,
      final LivingEntity holder,
      final VampireEntity vampire,
      final float before) {
    final float expected = expected(holder, vampire);
    context.assertTrue(
        Math.abs(before - vampire.getHealth() - expected) < 0.01F,
        "the spear deals 6 and 2 more to a vampire, "
            + expected
            + " after the feud scale, took "
            + (before - vampire.getHealth()));
  }

  private static void assertStopped(
      final TestContext context,
      final LivingEntity holder,
      final VampireEntity vampire,
      final float before) {
    assertHurt(context, holder, vampire, before);
    context.assertTrue(Holds.staggered(vampire), "the vampire is staggered");
    context.assertTrue(vampire.getVelocity().horizontalLength() < 1.0E-6, "the charge stops");
    context.assertFalse(Charges.charging(vampire, 10), "the charge is spent");
  }

  @GameTest(templateName = ARENA, tickLimit = START + CHANGE_TICKS + 5)
  public void eachFormHasTheSpearsDamagePaceReachAndBrace(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    final double[] plain = {0.0, 0.0, 0.0};
    final ItemStack[] held = {ItemStack.EMPTY};
    context.runAtTick(
        START - 1,
        () -> {
          plain[0] = player.getAttributeValue(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE);
          plain[1] = player.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
          plain[2] = player.getAttributeValue(EntityAttributes.GENERIC_JUMP_STRENGTH);
          held[0] = arm(player, TrickItems.BOAR_SPEAR, TrickForm.SHORT);
        });
    context.runAtTick(
        START,
        () -> {
          context.assertEquals(
              player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE),
              4.0,
              "the short form deals 4");
          context.assertTrue(
              Math.abs(player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_SPEED) - 20.0 / 14)
                  < 1.0E-6,
              "the short form strikes every 14 ticks");
          context.assertTrue(
              Math.abs(
                      player.getAttributeValue(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE)
                          - (plain[0] + 1.0))
                  < 1.0E-6,
              "the short form adds 1 reach");
          context.assertFalse(Braces.braced(player), "the short form does not brace");
          FormChanges.press(player);
        });
    context.runAtTick(
        START + CHANGE_TICKS + 1,
        () -> {
          context.assertTrue(TrickComponents.form(held[0]) == TrickForm.LONG, "the spear let out");
          reapply(player, held[0]);
          context.assertEquals(
              player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE),
              6.0,
              "the long form deals 6");
          context.assertTrue(
              Math.abs(player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_SPEED) - 20.0 / 22)
                  < 1.0E-6,
              "the long form strikes every 22 ticks");
          context.assertTrue(
              Math.abs(
                      player.getAttributeValue(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE)
                          - (plain[0] + 2.5))
                  < 1.0E-6,
              "the long form adds 2.5 reach");
          context.assertTrue(
              Math.abs(
                      player.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED)
                          - plain[1] * 0.6)
                  < 1.0E-6,
              "the braced holder moves at 60%");
          context.assertTrue(
              Math.abs(
                      player.getAttributeValue(EntityAttributes.GENERIC_JUMP_STRENGTH)
                          - plain[2] * 0.9)
                  < 1.0E-6,
              "the braced holder jumps no higher than a block");
          context.assertTrue(Braces.braced(player), "the long form braces");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aBracedHolderCannotSprint(final TestContext context) {
    final ServerPlayerEntity player = braced(context);
    context.runAtTick(
        START,
        () -> {
          player.setSprinting(true);
          context.assertFalse(player.isSprinting(), "a braced holder cannot sprint");
          arm(player, TrickItems.BOAR_SPEAR, TrickForm.SHORT);
          player.setSprinting(true);
          context.assertTrue(player.isSprinting(), "the short form lets the holder sprint");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + STAGGER_TICKS + 5)
  public void aLeapFromTheFrontIsStoppedHurtAndStaggeredForTwoAndAHalfSeconds(
      final TestContext context) {
    final ServerPlayerEntity player = braced(context);
    final VampireEntity vampire = charger(context, IN_FRONT, player);
    context.runAtTick(
        START,
        () -> {
          final float before = vampire.getHealth();
          charge(vampire, new Vec3d(0.0, 0.4, -1.2));
          Braces.tick(player);
          assertStopped(context, player, vampire, before);
        });
    context.runAtTick(
        START + STAGGER_TICKS - 1,
        () ->
            context.assertTrue(
                Holds.staggered(vampire), "still staggered just before 2.5 seconds"));
    context.runAtTick(
        START + STAGGER_TICKS + 1,
        () -> {
          context.assertFalse(Holds.staggered(vampire), "the stagger ends after 2.5 seconds");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aDashFromTheFrontIsStoppedHurtAndStaggered(final TestContext context) {
    final ServerPlayerEntity player = braced(context);
    final VampireEntity vampire = charger(context, IN_FRONT, player);
    context.runAtTick(
        START,
        () -> {
          final float before = vampire.getHealth();
          charge(vampire, new Vec3d(0.0, 0.0, -1.6));
          Braces.tick(player);
          assertStopped(context, player, vampire, before);
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 10)
  public void aPounceThatLandsOnTheBraceIsStoppedAndPinsNoOne(final TestContext context) {
    final ServerPlayerEntity player = braced(context);
    final VampireEntity vampire = charger(context, new BlockPos(3, 2, 3), player);
    final float[] before = {0.0F};
    context.runAtTick(
        START,
        () -> {
          before[0] = vampire.getHealth();
          Charges.start(vampire);
          Pounces.start(vampire, player, new PouncePower(8.0F, 40, 20));
        });
    context.runAtTick(
        START + 3,
        () -> {
          assertHurt(context, player, vampire, before[0]);
          context.assertTrue(Holds.staggered(vampire), "the pouncer is staggered");
          context.assertFalse(Holds.pinned(player), "the holder is not pinned");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aVampireThatWalksInIsNotStopped(final TestContext context) {
    final ServerPlayerEntity player = braced(context);
    final VampireEntity vampire = charger(context, IN_FRONT, player);
    context.runAtTick(
        START,
        () -> {
          final float before = vampire.getHealth();
          vampire.setVelocity(0.0, 0.0, -0.2);
          Braces.tick(player);
          context.assertEquals(vampire.getHealth(), before, "a walking vampire is not hurt");
          context.assertFalse(Holds.staggered(vampire), "a walking vampire is not staggered");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aChargeFromBehindIsNotStopped(final TestContext context) {
    final ServerPlayerEntity player = braced(context);
    final VampireEntity vampire = charger(context, BEHIND, player);
    context.runAtTick(
        START,
        () -> {
          final float before = vampire.getHealth();
          charge(vampire, new Vec3d(0.0, 0.4, 1.2));
          Braces.tick(player);
          context.assertEquals(vampire.getHealth(), before, "a charge from behind is not hurt");
          context.assertFalse(Holds.staggered(vampire), "a charge from behind is not staggered");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + REST_TICKS + 10)
  public void theBraceStopsAtMostOneChargeEveryFourSeconds(final TestContext context) {
    final ServerPlayerEntity player = braced(context);
    final VampireEntity first = charger(context, IN_FRONT, player);
    final VampireEntity second = charger(context, new BlockPos(2, 2, 4), player);
    final float[] before = {0.0F};
    context.runAtTick(
        START,
        () -> {
          charge(first, new Vec3d(0.0, 0.4, -1.2));
          Braces.tick(player);
          context.assertTrue(Holds.staggered(first), "the first charge is stopped");
        });
    context.runAtTick(
        START + REST_TICKS - 5,
        () -> {
          before[0] = second.getHealth();
          charge(second, new Vec3d(0.0, 0.4, -1.2));
          Braces.tick(player);
          context.assertEquals(
              second.getHealth(), before[0], "a charge inside the rest is not hurt");
          context.assertFalse(Holds.staggered(second), "a charge inside the rest is not stopped");
        });
    context.runAtTick(
        START + REST_TICKS + 1,
        () -> {
          charge(second, new Vec3d(0.0, 0.4, -1.2));
          Braces.tick(player);
          context.assertTrue(Holds.staggered(second), "after four seconds the brace stops again");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + CHANGE_TICKS + 10)
  public void aHunterLetsItsSpearOutAndItsBraceStopsALeap(final TestContext context) {
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, HOLDER);
    hunter.setAiDisabled(true);
    TestHunters.unskilled(context, hunter);
    hunter.refreshPositionAndAngles(hunter.getX(), hunter.getY(), hunter.getZ(), 0.0F, 0.0F);
    hunter.setHeadYaw(0.0F);
    hunter.setBodyYaw(0.0F);
    arm(hunter, TrickItems.BOAR_SPEAR, TrickForm.SHORT);
    final VampireEntity vampire = charger(context, IN_FRONT, hunter);
    final float[] before = {0.0F};
    context.runAtTick(START, () -> FormChanges.press(hunter));
    context.runAtTick(
        START + CHANGE_TICKS + 2,
        () -> {
          context.assertEquals(
              TrickComponents.form(hunter.getMainHandStack()),
              TrickForm.LONG,
              "the hunter let its spear out");
          context.assertTrue(Braces.braced(hunter), "the hunter is braced");
          before[0] = vampire.getHealth();
          charge(vampire, new Vec3d(0.0, 0.4, -1.2));
        });
    context.runAtTick(
        START + CHANGE_TICKS + 4,
        () -> {
          assertHurt(context, hunter, vampire, before[0]);
          context.assertTrue(Holds.staggered(vampire), "the leaper is staggered");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void smithingTakesOnePatternASwordAndThreeIngots(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    context.runAtTick(
        START,
        () -> {
          final SmithingScreenHandler table = table(context, player);
          table
              .getSlot(SmithingScreenHandler.TEMPLATE_ID)
              .setStack(new ItemStack(TrickItems.BOAR_SPEAR_PATTERN, 2));
          table
              .getSlot(SmithingScreenHandler.EQUIPMENT_ID)
              .setStack(new ItemStack(Items.IRON_SWORD));
          table
              .getSlot(SmithingScreenHandler.MATERIAL_ID)
              .setStack(new ItemStack(Items.IRON_INGOT, 5));
          table.updateResult();
          final ItemStack made = table.getSlot(SmithingScreenHandler.OUTPUT_ID).getStack().copy();
          context.assertTrue(made.isOf(TrickItems.BOAR_SPEAR), "the table makes a boar spear");
          context.assertEquals(made.getCount(), 1, "the table makes one");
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
              "the sword is used");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void eachGradeTakesOneAdditionAndKeepsTheFormAndWear(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    context.runAtTick(
        START,
        () -> {
          final ItemStack spear = new ItemStack(TrickItems.BOAR_SPEAR);
          spear.set(TrickComponents.FORM, TrickForm.LONG);
          spear.setDamage(TrickItems.BOAR_SPEAR_DURABILITY / 2);
          final ItemStack silver =
              grade(context, player, spear, new ItemStack(GearItems.SILVER_INGOT, 3));
          context.assertTrue(silver.isOf(TrickItems.SILVER_BOAR_SPEAR), "silver edges the spear");
          context.assertTrue(
              TrickComponents.form(silver) == TrickForm.LONG, "the silver grade keeps the form");
          context.assertEquals(
              silver.getDamage(),
              TrickItems.SILVER_BOAR_SPEAR_DURABILITY / 2,
              "the silver grade keeps the share of wear");
          final ItemStack ashen =
              grade(context, player, silver, new ItemStack(EldestSpoils.ASH, 3));
          context.assertTrue(
              ashen.isOf(TrickItems.ASHEN_SILVER_BOAR_SPEAR), "ash of the Eldest finishes it");
          context.assertTrue(
              TrickComponents.form(ashen) == TrickForm.LONG, "the ashen grade keeps the form");
          context.assertEquals(
              ashen.getDamage(),
              TrickItems.ASHEN_SILVER_BOAR_SPEAR_DURABILITY / 2,
              "the ashen grade keeps the share of wear");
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
                      new ItemStack(TrickItems.BOAR_SPEAR_PATTERN),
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
              made.isOf(TrickItems.BOAR_SPEAR_PATTERN), "the grid copies the pattern");
          context.assertEquals(made.getCount(), 2, "a copy gives two");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void theGuildMasterSellsThePatternToAVeteranAndTheSpearToAMaster(
      final TestContext context) {
    context.runAtTick(
        START,
        () -> {
          final var offers = context.getWorld().getRegistryManager().get(GuildData.OFFER);
          final GuildOffer pattern =
              offers.get(Identifier.of(Nightborn.MOD_ID, "boar_spear_pattern"));
          final GuildOffer spear = offers.get(Identifier.of(Nightborn.MOD_ID, "boar_spear"));
          context.assertTrue(pattern != null && spear != null, "both offers load");
          context.assertTrue(
              pattern.gives().isOf(TrickItems.BOAR_SPEAR_PATTERN)
                  && pattern.gives().getCount() == 1,
              "the pattern offer gives one pattern");
          context.assertEquals(pattern.wants().count(), 24, "the pattern costs 24 emeralds");
          context.assertEquals(pattern.alsoWants().orElseThrow().count(), 4, "and 4 silver ingots");
          context.assertEquals(pattern.maxUses(), 1, "one pattern in stock");
          context.assertEquals(
              pattern.rank().orElseThrow(),
              Identifier.of(Nightborn.MOD_ID, "veteran"),
              "to a Veteran");
          context.assertTrue(
              spear.gives().isOf(TrickItems.BOAR_SPEAR), "the spear offer gives a boar spear");
          context.assertEquals(spear.wants().count(), 48, "the spear costs 48 emeralds");
          context.assertEquals(spear.alsoWants().orElseThrow().count(), 8, "and 8 silver ingots");
          context.assertEquals(
              spear.rank().orElseThrow(), Identifier.of(Nightborn.MOD_ID, "master"), "to a Master");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aHunterCampChestCanHoldTheSpearPattern(final TestContext context) {
    context.runAtTick(
        START,
        () -> {
          final LootTable loot =
              context
                  .getWorld()
                  .getServer()
                  .getReloadableRegistries()
                  .getLootTable(
                      RegistryKey.of(
                          RegistryKeys.LOOT_TABLE,
                          Identifier.of(Nightborn.MOD_ID, "chests/hunter_camp")));
          int found = 0;
          for (long seed = 0; seed < 400; seed++) {
            found +=
                loot
                    .generateLoot(
                        new LootContextParameterSet.Builder(context.getWorld())
                            .add(LootContextParameters.ORIGIN, context.getAbsolute(Vec3d.ZERO))
                            .build(LootContextTypes.CHEST),
                        seed)
                    .stream()
                    .filter(stack -> stack.isOf(TrickItems.BOAR_SPEAR_PATTERN))
                    .mapToInt(ItemStack::getCount)
                    .sum();
          }
          context.assertTrue(
              found >= 5 && found <= 40,
              "about one camp chest in twenty holds the pattern, found " + found + " in 400");
          context.complete();
        });
  }

  private static SmithingScreenHandler table(
      final TestContext context, final ServerPlayerEntity player) {
    return new SmithingScreenHandler(
        0,
        player.getInventory(),
        ScreenHandlerContext.create(context.getWorld(), context.getAbsolutePos(BlockPos.ORIGIN)));
  }

  private static ItemStack grade(
      final TestContext context,
      final ServerPlayerEntity player,
      final ItemStack base,
      final ItemStack addition) {
    final int additions = addition.getCount();
    final SmithingScreenHandler table = table(context, player);
    table.getSlot(SmithingScreenHandler.EQUIPMENT_ID).setStack(base.copy());
    table.getSlot(SmithingScreenHandler.MATERIAL_ID).setStack(addition);
    table.updateResult();
    final ItemStack made = table.getSlot(SmithingScreenHandler.OUTPUT_ID).getStack().copy();
    table.getSlot(SmithingScreenHandler.OUTPUT_ID).onTakeItem(player, made);
    context.assertEquals(
        table.getSlot(SmithingScreenHandler.MATERIAL_ID).getStack().getCount(),
        additions - 1,
        "a grade takes exactly one addition");
    return made;
  }
}
