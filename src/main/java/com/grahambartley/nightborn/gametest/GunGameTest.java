package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.coffin.CoffinRise;
import com.grahambartley.nightborn.gun.BallEntity;
import com.grahambartley.nightborn.gun.GunComponents;
import com.grahambartley.nightborn.gun.GunItem;
import com.grahambartley.nightborn.gun.GunItems;
import com.grahambartley.nightborn.gun.GunState;
import com.grahambartley.nightborn.gun.Gunfire;
import com.grahambartley.nightborn.gun.Reloader;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.village.Villages;
import com.grahambartley.nightborn.village.WitnessReports;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BundleContentsComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class GunGameTest implements FabricGameTest {

  static final String ARENA = VampireMobGameTest.ARENA;
  static final String YARD = VillageSuspicionGameTest.YARD;
  static final String WAKE_BATCH = "gun-wake";
  static final String QUIET_BATCH = "gun-quiet";
  static final String GUN_BATCH = "gun";
  static final int START = TestPlayers.READY;
  static final int RELOADED = START + 240;
  static final Item CARTRIDGE_BOX =
      Registries.ITEM.get(Identifier.of("nightborn", "cartridge_box"));

  @BeforeBatch(batchId = WAKE_BATCH)
  public void pinNoonForWaking(final ServerWorld world) {
    WorldClock.freeze(world, WorldClock.NOON);
  }

  @AfterBatch(batchId = WAKE_BATCH)
  public void releaseAfterWaking(final ServerWorld world) {
    WorldClock.release(world);
  }

  @BeforeBatch(batchId = QUIET_BATCH)
  public void pinNoonForTheVillage(final ServerWorld world) {
    WorldClock.freeze(world, WorldClock.NOON);
    WitnessReports.clear();
  }

  @AfterBatch(batchId = QUIET_BATCH)
  public void releaseAfterTheVillage(final ServerWorld world) {
    WorldClock.release(world);
    WitnessReports.clear();
  }

  private static ItemStack gun(final GunState state) {
    final ItemStack gun = new ItemStack(GunItems.WHEELLOCK_PISTOL);
    GunComponents.set(gun, state);
    return gun;
  }

  private static ItemStack loaded(final Item ball) {
    return gun(GunState.EMPTY.filled(20).primed().seated(new ItemStack(ball)).rammed());
  }

  private static ItemStack box(final ItemStack... held) {
    final ItemStack box = new ItemStack(CARTRIDGE_BOX);
    box.set(DataComponentTypes.BUNDLE_CONTENTS, new BundleContentsComponent(List.of(held)));
    return box;
  }

  private static int inBox(final ItemStack box, final Item item) {
    return box
        .getOrDefault(DataComponentTypes.BUNDLE_CONTENTS, BundleContentsComponent.DEFAULT)
        .stream()
        .filter(stack -> stack.isOf(item))
        .mapToInt(ItemStack::getCount)
        .sum();
  }

  private static ItemStack carriedBox(final ServerPlayerEntity player) {
    for (int slot = 0; slot < player.getInventory().size(); slot++) {
      if (player.getInventory().getStack(slot).isOf(CARTRIDGE_BOX)) {
        return player.getInventory().getStack(slot);
      }
    }
    return ItemStack.EMPTY;
  }

  private static String held(final ServerPlayerEntity player) {
    final StringBuilder out = new StringBuilder("[");
    for (int slot = 0; slot < player.getInventory().size(); slot++) {
      final ItemStack stack = player.getInventory().getStack(slot);
      if (!stack.isEmpty()) {
        out.append(slot).append('=').append(stack.getCount()).append(' ').append(stack.getItem());
        if (stack.isOf(CARTRIDGE_BOX)) {
          out.append(" holding ")
              .append(
                  inBox(stack, GunItems.SILVER_BALL)
                      + inBox(stack, GunItems.IRON_BALL)
                      + inBox(stack, Items.GUNPOWDER));
        }
        out.append(", ");
      }
    }
    return out.append("] vampire=")
        .append(com.grahambartley.nightborn.vampire.Vampires.isVampire(player))
        .append(" using=")
        .append(player.isUsingItem())
        .append(" alive=")
        .append(player.isAlive())
        .append(" worn=")
        .append(
            com.grahambartley.nightborn.accessory.WornStores.worn(player).stream()
                .map(worn -> worn.stack().getItem().toString())
                .toList())
        .append(" dropped=")
        .append(
            player
                .getServerWorld()
                .getEntitiesByClass(
                    net.minecraft.entity.ItemEntity.class,
                    player.getBoundingBox().expand(16.0),
                    item -> true)
                .stream()
                .map(item -> item.getStack().getItem().toString())
                .toList())
        .append(" selected=")
        .append(player.getInventory().selectedSlot)
        .toString();
  }

  private static void startReload(final ServerPlayerEntity player) {
    player.interactionManager.interactItem(
        player, player.getServerWorld(), player.getMainHandStack(), Hand.MAIN_HAND);
  }

  @GameTest(templateName = ARENA, batchId = GUN_BATCH, tickLimit = RELOADED + 5)
  public void aReloadTakesOneBallAndOneShotOfPowder(final TestContext context) {
    final ServerPlayerEntity player = TestPlayers.hunter(context, new BlockPos(2, 2, 2));
    context.runAtTick(
        START,
        () -> {
          player.setStackInHand(Hand.MAIN_HAND, gun(GunState.EMPTY.filled(20)));
          player.getInventory().insertStack(new ItemStack(GunItems.IRON_BALL, 3));
          startReload(player);
          context.assertTrue(GunItem.reloading(player), "holding use starts the reload");
        });
    context.runAtTick(
        RELOADED,
        () -> {
          final GunState state = GunComponents.state(player.getMainHandStack());
          context.assertTrue(state.loaded(), "three steps load the gun");
          context.assertEquals(19, state.powder(), "the reload spends one shot of powder");
          context.assertEquals(
              2, player.getInventory().count(GunItems.IRON_BALL), "the reload takes one ball");
          context.assertEquals(
              0, player.getMainHandStack().getDamage(), "holding use past the reload never fires");
          context.assertTrue(
              context
                  .getWorld()
                  .getEntitiesByClass(
                      BallEntity.class, context.getTestBox().expand(8.0), ball -> true)
                  .isEmpty(),
              "no ball leaves a gun still held drawn");
          player.stopUsingItem();
          context.assertTrue(
              GunItem.loaded(player.getMainHandStack()), "letting go keeps the gun loaded");
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(templateName = ARENA, batchId = GUN_BATCH, tickLimit = START + 5)
  public void aShotSpendsTheBallAndOnePointOfTheGun(final TestContext context) {
    final ServerPlayerEntity player = TestPlayers.hunter(context, new BlockPos(2, 2, 2));
    context.runAtTick(
        START,
        () -> {
          player.setStackInHand(Hand.MAIN_HAND, loaded(GunItems.IRON_BALL));
          player.getInventory().insertStack(new ItemStack(GunItems.IRON_BALL, 3));
          player.setPitch(90.0F);
          startReload(player);
          final ItemStack gun = player.getMainHandStack();
          final GunState state = GunComponents.state(gun);
          context.assertFalse(state.loaded(), "the shot empties the gun");
          context.assertEquals(1, state.fouling(), "the shot fouls the bore once");
          context.assertEquals(1, gun.getDamage(), "the shot costs one point of the gun");
          context.assertEquals(
              3, player.getInventory().count(GunItems.IRON_BALL), "firing takes no spare ball");
          context.assertEquals(
              1,
              context
                  .getWorld()
                  .getEntitiesByClass(
                      BallEntity.class, context.getTestBox().expand(8.0), ball -> true)
                  .size(),
              "one ball is in the air");
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(templateName = ARENA, batchId = GUN_BATCH, tickLimit = RELOADED + 5)
  public void aDryGunDrawsPowderAndBallFromTheBoxFirst(final TestContext context) {
    final ServerPlayerEntity player = TestPlayers.hunter(context, new BlockPos(2, 2, 2));
    context.runAtTick(
        START,
        () -> {
          player.setStackInHand(Hand.MAIN_HAND, gun(GunState.EMPTY));
          player
              .getInventory()
              .insertStack(
                  box(new ItemStack(Items.GUNPOWDER), new ItemStack(GunItems.SILVER_BALL)));
          player.getInventory().insertStack(new ItemStack(Items.GUNPOWDER));
          player.getInventory().insertStack(new ItemStack(GunItems.IRON_BALL));
          startReload(player);
        });
    context.runAtTick(
        RELOADED,
        () -> {
          final GunState state = GunComponents.state(player.getMainHandStack());
          context.assertTrue(state.loaded(), "four steps load a dry gun");
          context.assertTrue(
              state.round().isOf(GunItems.SILVER_BALL),
              "the ball comes from the box " + held(player));
          context.assertEquals(19, state.powder(), "one gunpowder fills the charge");
          final ItemStack box = carriedBox(player);
          context.assertFalse(box.isEmpty(), "the box is still carried");
          context.assertEquals(0, inBox(box, Items.GUNPOWDER), "the box gave its gunpowder");
          context.assertEquals(0, inBox(box, GunItems.SILVER_BALL), "the box gave its ball");
          context.assertEquals(
              1, player.getInventory().count(Items.GUNPOWDER), "the loose gunpowder is kept");
          context.assertEquals(
              1, player.getInventory().count(GunItems.IRON_BALL), "the loose ball is kept");
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(templateName = ARENA, batchId = GUN_BATCH, tickLimit = RELOADED + 10)
  public void aBallTakenFromABoxIsNotThereForTheNextHand(final TestContext context) {
    final ServerPlayerEntity first = TestPlayers.hunter(context, new BlockPos(2, 2, 2));
    final ServerPlayerEntity second = TestPlayers.hunter(context, new BlockPos(5, 2, 5));
    context.runAtTick(
        START,
        () -> {
          first.setStackInHand(Hand.MAIN_HAND, gun(GunState.EMPTY.filled(20)));
          second.setStackInHand(Hand.MAIN_HAND, gun(GunState.EMPTY.filled(20)));
          first.getInventory().insertStack(box(new ItemStack(GunItems.IRON_BALL)));
          startReload(first);
        });
    context.runAtTick(
        RELOADED,
        () -> {
          context.assertTrue(
              GunItem.loaded(first.getMainHandStack()),
              "the first hand loads from the box " + held(first));
          final ItemStack handed = carriedBox(first).copyAndEmpty();
          context.assertFalse(handed.isEmpty(), "the first hand still carries the box");
          second.getInventory().insertStack(handed);
          final ItemStack received = carriedBox(second);
          context.assertFalse(
              Reloader.canStart(second, second.getMainHandStack()),
              "the emptied box gives the second hand nothing");
          context.assertEquals(0, inBox(received, GunItems.IRON_BALL), "the box stays empty");
          TestPlayers.finish(context, first, second);
        });
  }

  @GameTest(templateName = ARENA, batchId = GUN_BATCH, tickLimit = START + 100)
  public void aCleaningTakesOneUseAndClearsOnlyTheFouling(final TestContext context) {
    final ServerPlayerEntity player = TestPlayers.hunter(context, new BlockPos(2, 2, 2));
    final GunState fouled =
        new GunState(7, new ItemStack(GunItems.IRON_BALL), GunState.STEPS, 15, 3);
    context.runAtTick(
        START,
        () -> {
          player.setStackInHand(Hand.MAIN_HAND, gun(fouled));
          player.setStackInHand(Hand.OFF_HAND, new ItemStack(GunItems.CLEANING_KIT));
          player.interactionManager.interactItem(
              player, player.getServerWorld(), player.getOffHandStack(), Hand.OFF_HAND);
        });
    context.runAtTick(
        START + 30,
        () -> {
          context.assertEquals(
              15,
              GunComponents.state(player.getMainHandStack()).fouling(),
              "the bore is still fouled halfway through the cleaning");
          context.assertEquals(
              0, player.getOffHandStack().getDamage(), "the kit is not spent before the end");
        });
    context.runAtTick(
        START + 90,
        () -> {
          context.assertEquals(
              fouled.cleaned(),
              GunComponents.state(player.getMainHandStack()),
              "cleaning clears the fouling and keeps the load");
          context.assertEquals(
              1, player.getOffHandStack().getDamage(), "a cleaning takes one use of the kit");
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(templateName = ARENA, batchId = GUN_BATCH, tickLimit = START + 20)
  public void aSilverBallHurtsAVampireMoreThanAnIronOne(final TestContext context) {
    final ServerPlayerEntity shooter = TestPlayers.hunter(context, new BlockPos(3, 2, 3));
    final VampireEntity ironStruck = VampireMobGameTest.still(context, new BlockPos(1, 2, 3));
    final VampireEntity silverStruck = VampireMobGameTest.still(context, new BlockPos(5, 2, 3));
    final float[] before = new float[2];
    context.runAtTick(1, () -> shooter.setStackInHand(Hand.MAIN_HAND, loaded(GunItems.IRON_BALL)));
    context.runAtTick(
        START,
        () -> {
          before[0] = ironStruck.getHealth();
          before[1] = silverStruck.getHealth();
          fire(context, shooter, loaded(GunItems.IRON_BALL), ironStruck);
          fire(context, shooter, loaded(GunItems.SILVER_BALL), silverStruck);
        });
    context.runAtTick(
        START + 15,
        () -> {
          final float iron = before[0] - ironStruck.getHealth();
          final float silver = before[1] - silverStruck.getHealth();
          context.assertTrue(iron > 0.0F, "the iron ball hits, lost " + iron);
          context.assertTrue(
              silver > iron, "silver bites deeper: silver " + silver + ", iron " + iron);
          TestPlayers.finish(context, shooter);
        });
  }

  private static void fire(
      final TestContext context,
      final ServerPlayerEntity shooter,
      final ItemStack gun,
      final LivingEntity target) {
    context.assertEquals(
        Gunfire.Outcome.FIRED,
        Gunfire.fire(context.getWorld(), shooter, Hand.MAIN_HAND, gun, 0.0F, target),
        "a clean loaded gun fires");
  }

  @GameTest(templateName = ARENA, batchId = WAKE_BATCH, tickLimit = START + 10)
  public void aShotWakesTheSleepingHouse(final TestContext context) {
    final BlockPos head = CoffinStage.coffin(context, new BlockPos(1, 2, 1), Direction.SOUTH);
    final VampireEntity sleeper = VampireMobGameTest.still(context, head.south());
    sleeper.settleAt(context.getAbsolutePos(new BlockPos(1, 2, 4)));
    final ServerPlayerEntity hunter = TestPlayers.hunter(context, new BlockPos(1, 2, 6));
    context.runAtTick(1, () -> sleeper.sleep(context.getAbsolutePos(head)));
    context.runAtTick(
        START,
        () -> {
          context.assertFalse(CoffinRise.rising(sleeper), "the house sleeps before the shot");
          final ItemStack gun = loaded(GunItems.IRON_BALL);
          hunter.setStackInHand(Hand.MAIN_HAND, gun);
          Gunfire.fire(context.getWorld(), hunter, Hand.MAIN_HAND, gun, 0.0F, null);
          context.assertTrue(CoffinRise.rising(sleeper), "one shot wakes the house");
          TestPlayers.finish(context, hunter);
        });
  }

  @GameTest(templateName = YARD, batchId = QUIET_BATCH, tickLimit = START + 10)
  public void aShotInFrontOfAVillagerRaisesNoSuspicion(final TestContext context) {
    context.setBlockState(VillageSuspicionGameTest.BELL, Blocks.BELL);
    final VillagerEntity villager = context.spawnEntity(EntityType.VILLAGER, new BlockPos(4, 2, 4));
    villager.setAiDisabled(true);
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(4, 2, 6));
    context.runAtTick(
        START,
        () -> {
          final ItemStack gun = loaded(GunItems.IRON_BALL);
          vampire.setStackInHand(Hand.MAIN_HAND, gun);
          context.assertEquals(
              Gunfire.Outcome.FIRED,
              Gunfire.fire(context.getWorld(), vampire, Hand.MAIN_HAND, gun, 0.0F, villager),
              "a vampire can fire a pistol");
          context.assertTrue(
              Villages.of(context.getWorld())
                  .at(context.getAbsolutePos(VillageSuspicionGameTest.BELL))
                  .isEmpty(),
              "a gunshot adds no suspicion");
          TestPlayers.finish(context, vampire);
        });
  }
}
