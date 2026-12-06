package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.censer.CenserComponents;
import com.grahambartley.nightborn.censer.CenserEntities;
import com.grahambartley.nightborn.censer.CenserSmokeEntity;
import com.grahambartley.nightborn.censer.CenserSwings;
import com.grahambartley.nightborn.censer.Incense;
import com.grahambartley.nightborn.censer.IncenseRefill;
import com.grahambartley.nightborn.eldest.EldestSpoils;
import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.gear.HunterWeapon;
import com.grahambartley.nightborn.gear.HunterWeapons;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.trick.FormStats;
import com.grahambartley.nightborn.trick.TrickComponents;
import com.grahambartley.nightborn.trick.TrickForm;
import com.grahambartley.nightborn.trick.TrickItems;
import com.grahambartley.nightborn.trick.TrickStamp;
import com.grahambartley.nightborn.ward.BurningHands;
import com.grahambartley.nightborn.ward.CrucifixRaising;
import com.grahambartley.nightborn.ward.Wards;
import com.grahambartley.nightborn.weakened.Weakened;
import com.grahambartley.nightborn.weakened.WeakenedPowers;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.SmithingScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ClickType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public class CenserFlailGameTest implements FabricGameTest {

  static final String ARENA = "nightborn:vampire_arena";
  static final int START = 5;
  static final int FORMED = 8;
  static final int PACE = 24;

  private static ItemStack hold(
      final LivingEntity holder, final Item item, final TrickForm form, final int incense) {
    final ItemStack censer = new ItemStack(item);
    censer.set(TrickComponents.FORM, form);
    censer.set(CenserComponents.INCENSE, new Incense(incense, 60));
    TrickStamp.stamp(censer, holder.getRegistryManager());
    holder.equipStack(EquipmentSlot.MAINHAND, censer);
    censer.applyAttributeModifiers(
        EquipmentSlot.MAINHAND,
        (attribute, modifier) -> {
          if (holder.getAttributes().hasAttribute(attribute)) {
            holder.getAttributeInstance(attribute).overwritePersistentModifier(modifier);
          }
        });
    return censer;
  }

  private static void numbers(
      final TestContext context,
      final ItemStack censer,
      final boolean sweep,
      final float strike,
      final double strikeReach) {
    final FormStats stats =
        TrickComponents.stats(censer).orElseThrow().of(TrickComponents.form(censer));
    final HunterWeapon weapon = HunterWeapons.of(context.getWorld().getRegistryManager(), censer);
    context.assertEquals(weapon.vampireDamage(), 2.5F, "it deals 2.5 more to a vampire");
    context.assertEquals(weapon.windowMultiplier(), 7.5, "a window blow deals seven and a half times");
    context.assertEquals(stats.sweep(), sweep, "it sweeps only when let out");
    context.assertEquals(stats.changeStrike().damage(), strike, "the change strike's damage");
    context.assertEquals(stats.changeStrike().reach(), strikeReach, "the change strike's reach");
  }

  private static ServerPlayerEntity faithful(final TestContext context, final Vec3d at) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    player.changeGameMode(GameMode.SURVIVAL);
    final Vec3d spot = context.getAbsolute(at);
    player.refreshPositionAndAngles(spot.x, spot.y, spot.z, 0.0F, 0.0F);
    player.setHeadYaw(0.0F);
    player.setBodyYaw(0.0F);
    return player;
  }

  private static VampireEntity vampire(final TestContext context, final BlockPos at) {
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, at);
    vampire.setAiDisabled(true);
    vampire.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE).setBaseValue(1.0);
    return vampire;
  }

  private static List<? extends CenserSmokeEntity> clouds(
      final TestContext context, final LivingEntity holder) {
    return context
        .getWorld()
        .getEntitiesByType(CenserEntities.CENSER_SMOKE, cloud -> cloud.ownedBy(holder));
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
    context.runAtTick(
        START,
        () -> {
          final double plain =
              player.getAttributeValue(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE);
          numbers(
              context, hold(player, TrickItems.CENSER_FLAIL, TrickForm.SHORT, 0), false, 7.0F, 0.0);
          context.assertEquals(
              player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE),
              6.0,
              "held close it deals 6");
          context.assertTrue(
              Math.abs(player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_SPEED) - 20.0 / 12)
                  < 1.0E-6,
              "held close it strikes every 12 ticks");
          context.assertTrue(
              Math.abs(
                      player.getAttributeValue(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE)
                          - plain)
                  < 1.0E-6,
              "held close it reaches no further");
          numbers(
              context, hold(player, TrickItems.CENSER_FLAIL, TrickForm.LONG, 0), true, 8.0F, 2.0);
          context.assertEquals(
              player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE),
              7.0,
              "let out it deals 7");
          context.assertTrue(
              Math.abs(player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_SPEED) - 20.0 / 18)
                  < 1.0E-6,
              "let out it strikes every 18 ticks");
          context.assertTrue(
              Math.abs(
                      player.getAttributeValue(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE)
                          - plain
                          - 2.0)
                  < 1.0E-6,
              "let out it reaches 2 further");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + FORMED + 10)
  public void aLongSwingLaysSmokeThatWeakensAVampireAndNotAMan(final TestContext context) {
    final ServerPlayerEntity holder = faithful(context, new Vec3d(2.5, 2.0, 1.5));
    final ServerPlayerEntity man = faithful(context, new Vec3d(3.5, 2.0, 3.5));
    final VampireEntity vampire = vampire(context, new BlockPos(2, 2, 3));
    context.runAtTick(
        START,
        () -> {
          hold(holder, TrickItems.CENSER_FLAIL, TrickForm.LONG, 60);
          holder.attack(vampire);
          context.assertEquals(
              CenserComponents.incense(holder.getMainHandStack()).left(),
              59,
              "the swing burns one swing of incense");
          context.assertEquals(clouds(context, holder).size(), 1, "the swing lays one cloud");
        });
    context.runAtTick(
        START + FORMED,
        () -> {
          context.assertEquals(
              Weakened.sources(vampire).strength(CenserSmokeEntity.WEAKENED_SOURCE),
              25,
              "the vampire in the smoke is weakened by 25");
          context.assertEquals(
              Weakened.sources(man).strength(CenserSmokeEntity.WEAKENED_SOURCE),
              0,
              "a man in the smoke is not");
          context.assertFalse(
              WeakenedPowers.stopped(vampire, false), "smoke alone does not stop its powers");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + FORMED + Wards.SCAN_TICKS + 10)
  public void smokeAndARaisedCrucifixStopAVampiresPowers(final TestContext context) {
    final ServerPlayerEntity holder = faithful(context, new Vec3d(2.5, 2.0, 1.5));
    final VampireEntity vampire = vampire(context, new BlockPos(2, 2, 3));
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, new BlockPos(4, 2, 3));
    hunter.setAiDisabled(true);
    context.runAtTick(
        START,
        () -> {
          hold(holder, TrickItems.CENSER_FLAIL, TrickForm.LONG, 60);
          holder.attack(vampire);
          hunter.equipStack(EquipmentSlot.OFFHAND, new ItemStack(GearItems.GOLD_CRUCIFIX));
          context.assertTrue(
              CrucifixRaising.raise(hunter, Hand.OFF_HAND, ServerConfigService.current().wards()),
              "the hunter raises its crucifix");
        });
    context.runAtTick(
        START + FORMED + Wards.SCAN_TICKS,
        () -> {
          context.assertEquals(
              Weakened.sources(vampire).strength(CenserSmokeEntity.WEAKENED_SOURCE),
              25,
              "the smoke weakens by 25");
          context.assertTrue(
              WeakenedPowers.stopped(vampire, false),
              "smoke and a raised crucifix together pass the point where powers stop");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + PACE * 3 + 10)
  public void aFourthCloudRemovesTheOldest(final TestContext context) {
    final ServerPlayerEntity holder = faithful(context, new Vec3d(2.5, 2.0, 1.5));
    context.runAtTick(START, () -> hold(holder, TrickItems.CENSER_FLAIL, TrickForm.LONG, 60));
    for (int swing = 0; swing < 4; swing++) {
      context.runAtTick(START + 1 + (long) swing * PACE, () -> CenserSwings.blow(holder, null));
    }
    context.runAtTick(
        START + 2 + PACE * 3,
        () -> {
          final List<? extends CenserSmokeEntity> clouds = clouds(context, holder);
          context.assertEquals(clouds.size(), 3, "no more than three clouds hang at once");
          context.assertTrue(
              clouds.stream().allMatch(cloud -> cloud.age <= PACE * 2 + 1),
              "the oldest cloud is the one removed");
          context.assertEquals(
              CenserComponents.incense(holder.getMainHandStack()).left(),
              56,
              "four swings burn four swings of incense");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + PACE + 10)
  public void aSpentCenserLaysNoSmokeUntilCharcoalRefillsIt(final TestContext context) {
    final ServerPlayerEntity holder = faithful(context, new Vec3d(2.5, 2.0, 1.5));
    final ItemStack charcoal = new ItemStack(Items.CHARCOAL, 2);
    context.runAtTick(
        START,
        () -> {
          hold(holder, TrickItems.CENSER_FLAIL, TrickForm.LONG, 1);
          CenserSwings.blow(holder, null);
          context.assertEquals(clouds(context, holder).size(), 1, "the last incense lays a cloud");
          context.assertFalse(
              IncenseRefill.fill(holder, new ItemStack(Items.COAL), charcoal),
              "only a censer takes charcoal");
        });
    context.runAtTick(
        START + PACE + 1,
        () -> {
          CenserSwings.blow(holder, null);
          context.assertEquals(
              clouds(context, holder).size(), 1, "with no incense it swings and lays no smoke");
          final ItemStack censer = holder.getMainHandStack();
          context.assertTrue(
              IncenseRefill.fill(holder, censer, charcoal), "a spent censer takes charcoal");
          context.assertEquals(
              CenserComponents.incense(censer), Incense.full(60), "one charcoal is a full charge");
          context.assertEquals(charcoal.getCount(), 1, "exactly one charcoal is used");
          context.assertFalse(
              IncenseRefill.fill(holder, censer, charcoal), "a lit censer takes no more");
          context.assertEquals(charcoal.getCount(), 1, "so no charcoal is wasted");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + FORMED + 10)
  public void aHunterLetOutSwingsSmokeAndBurnsAsItHolds(final TestContext context) {
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, new BlockPos(2, 2, 1));
    hunter.setAiDisabled(true);
    final VampireEntity vampire = vampire(context, new BlockPos(2, 2, 3));
    context.runAtTick(
        START,
        () -> {
          hunter.setYaw(0.0F);
          hold(hunter, TrickItems.CENSER_FLAIL, TrickForm.LONG, 60);
          hunter.tryAttack(vampire);
          context.assertEquals(clouds(context, hunter).size(), 1, "the hunter's swing lays smoke");
        });
    context.runAtTick(
        START + FORMED,
        () -> {
          context.assertEquals(
              Weakened.sources(vampire).strength(CenserSmokeEntity.WEAKENED_SOURCE),
              25,
              "the hunter's smoke weakens the vampire");
          context.assertTrue(
              BurningHands.burns(hunter.getMainHandStack()), "a lit censer burns a vampire's hand");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aSwingThatIsNotABlowLaysNoSmoke(final TestContext context) {
    final ServerPlayerEntity holder = faithful(context, new Vec3d(2.5, 2.0, 1.5));
    context.runAtTick(
        START,
        () -> {
          hold(holder, TrickItems.CENSER_FLAIL, TrickForm.LONG, 60);
          holder.swingHand(Hand.MAIN_HAND, true);
          context.assertEquals(clouds(context, holder).size(), 0, "a power's swing lays no smoke");
          context.assertEquals(
              CenserComponents.incense(holder.getMainHandStack()).left(),
              60,
              "and burns no incense");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void charcoalDroppedOnASpentCenserRefillsItOnce(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    player.changeGameMode(GameMode.SURVIVAL);
    context.runAtTick(
        START,
        () -> {
          final ItemStack censer = new ItemStack(TrickItems.CENSER_FLAIL);
          censer.set(CenserComponents.INCENSE, new Incense(0, 60));
          player.getInventory().setStack(0, censer);
          final Slot slot = player.playerScreenHandler.getSlot(36);
          final ItemStack cursor = new ItemStack(Items.CHARCOAL, 2);
          final StackReference held = StackReference.of(() -> cursor, ignored -> {});
          context.assertTrue(
              censer.getItem().onClicked(censer, cursor, slot, ClickType.RIGHT, player, held),
              "the spent censer takes the charcoal");
          context.assertEquals(cursor.getCount(), 1, "exactly one charcoal is taken");
          context.assertEquals(
              CenserComponents.incense(censer), Incense.full(60), "it is a full charge");
          context.assertFalse(
              censer.getItem().onClicked(censer, cursor, slot, ClickType.RIGHT, player, held),
              "a lit censer takes no more");
          context.assertEquals(cursor.getCount(), 1, "so no charcoal is lost");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + PACE + 10)
  public void aHunterRelightsFromItsBeltAndKeepsItThroughASave(final TestContext context) {
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, new BlockPos(2, 2, 1));
    hunter.setAiDisabled(true);
    final VampireEntity vampire = vampire(context, new BlockPos(2, 2, 3));
    context.runAtTick(
        START,
        () -> {
          hunter.arm("nightborn:faithful");
          hunter.belt().fill(hunter.carriedKit(), 1.0F, 0.0F, 1.0F);
          context.assertEquals(hunter.belt().refills(), 2, "the kit carries 2 charcoal");
          hold(hunter, TrickItems.CENSER_FLAIL, TrickForm.LONG, 1);
          hunter.tryAttack(vampire);
          context.assertEquals(
              CenserComponents.incense(hunter.getMainHandStack()),
              Incense.full(60),
              "the burnt-out censer is relit at once");
          context.assertEquals(hunter.belt().refills(), 1, "one charcoal is used to relight it");
        });
    context.runAtTick(
        START + PACE + 1,
        () -> {
          hunter.tryAttack(vampire);
          final NbtCompound saved = new NbtCompound();
          hunter.writeNbt(saved);
          final HunterEntity loaded = context.spawnEntity(GuildMobs.HUNTER, new BlockPos(4, 2, 1));
          loaded.setAiDisabled(true);
          loaded.readNbt(saved);
          context.assertEquals(loaded.belt().refills(), 1, "the charcoal left survives a save");
          context.assertEquals(
              loaded.belt().incense(60), new Incense(59, 60), "the charge left survives a save");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void smithingTakesOnePatternOneLanternAndThreeGold(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    context.runAtTick(
        START,
        () -> {
          final SmithingScreenHandler table = table(context, player);
          table
              .getSlot(SmithingScreenHandler.TEMPLATE_ID)
              .setStack(new ItemStack(TrickItems.CENSER_FLAIL_PATTERN, 2));
          table
              .getSlot(SmithingScreenHandler.EQUIPMENT_ID)
              .setStack(new ItemStack(Items.LANTERN, 2));
          table
              .getSlot(SmithingScreenHandler.MATERIAL_ID)
              .setStack(new ItemStack(Items.GOLD_INGOT, 5));
          table.updateResult();
          final ItemStack made = table.getSlot(SmithingScreenHandler.OUTPUT_ID).getStack().copy();
          context.assertTrue(made.isOf(TrickItems.CENSER_FLAIL), "the table makes a censer flail");
          context.assertEquals(made.getCount(), 1, "one censer is made");
          table.getSlot(SmithingScreenHandler.OUTPUT_ID).onTakeItem(player, made);
          context.assertEquals(
              table.getSlot(SmithingScreenHandler.TEMPLATE_ID).getStack().getCount(),
              1,
              "one pattern is used");
          context.assertEquals(
              table.getSlot(SmithingScreenHandler.EQUIPMENT_ID).getStack().getCount(),
              1,
              "one lantern is used");
          context.assertEquals(
              table.getSlot(SmithingScreenHandler.MATERIAL_ID).getStack().getCount(),
              2,
              "three gold ingots are used");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void silverThenAshGradeTheCenserAndKeepItsFormAndIncense(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    context.runAtTick(
        START,
        () -> {
          final ItemStack iron = new ItemStack(TrickItems.CENSER_FLAIL);
          iron.set(TrickComponents.FORM, TrickForm.LONG);
          iron.set(CenserComponents.INCENSE, new Incense(30, 60));
          final SmithingScreenHandler silvering = table(context, player);
          silvering.getSlot(SmithingScreenHandler.EQUIPMENT_ID).setStack(iron);
          silvering
              .getSlot(SmithingScreenHandler.MATERIAL_ID)
              .setStack(new ItemStack(GearItems.SILVER_INGOT, 2));
          silvering.updateResult();
          final ItemStack silver =
              silvering.getSlot(SmithingScreenHandler.OUTPUT_ID).getStack().copy();
          context.assertTrue(silver.isOf(TrickItems.SILVER_CENSER_FLAIL), "silver edges it");
          silvering.getSlot(SmithingScreenHandler.OUTPUT_ID).onTakeItem(player, silver);
          context.assertEquals(
              silvering.getSlot(SmithingScreenHandler.MATERIAL_ID).getStack().getCount(),
              1,
              "one silver ingot is used");
          final SmithingScreenHandler ashing = table(context, player);
          ashing.getSlot(SmithingScreenHandler.EQUIPMENT_ID).setStack(silver);
          ashing
              .getSlot(SmithingScreenHandler.MATERIAL_ID)
              .setStack(new ItemStack(EldestSpoils.ASH));
          ashing.updateResult();
          final ItemStack ashen = ashing.getSlot(SmithingScreenHandler.OUTPUT_ID).getStack().copy();
          context.assertTrue(
              ashen.isOf(TrickItems.ASHEN_SILVER_CENSER_FLAIL), "ash makes it ashen");
          context.assertTrue(TrickComponents.form(ashen) == TrickForm.LONG, "it keeps its form");
          context.assertEquals(
              CenserComponents.incense(ashen), new Incense(30, 60), "it keeps its incense");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aCenserPatternCopiesIntoExactlyTwo(final TestContext context) {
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
                      new ItemStack(TrickItems.CENSER_FLAIL_PATTERN),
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
          context.assertTrue(made.isOf(TrickItems.CENSER_FLAIL_PATTERN), "the grid copies it");
          context.assertEquals(made.getCount(), 2, "a copy gives two");
          context.complete();
        });
  }
}
