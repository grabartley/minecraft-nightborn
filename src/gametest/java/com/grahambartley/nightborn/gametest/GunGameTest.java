package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.accessory.AccessoryItems;
import com.grahambartley.nightborn.coffin.CoffinRise;
import com.grahambartley.nightborn.gun.GunItems;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.village.Villages;
import com.grahambartley.nightborn.village.WitnessReports;
import com.grahambartley.shared.guns.api.GunContents;
import com.grahambartley.shared.guns.api.GunShooting;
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
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.jetbrains.annotations.Nullable;

public final class GunGameTest implements FabricGameTest {

  static final String ARENA = VampireMobGameTest.ARENA;
  static final String YARD = VillageSuspicionGameTest.YARD;
  static final String RELOAD_BATCH = "gun-reload";
  static final String CLEAN_BATCH = "gun-clean";
  static final String SILVER_BATCH = "gun-silver";
  static final String WAKE_BATCH = "gun-wake";
  static final String QUIET_BATCH = "gun-quiet";
  static final int START = TestPlayers.READY;
  static final int RELOADED = START + 240;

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

  private static ItemStack box(final ItemStack... held) {
    final ItemStack box = new ItemStack(AccessoryItems.of("cartridge_box"));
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
      if (player.getInventory().getStack(slot).isOf(AccessoryItems.of("cartridge_box"))) {
        return player.getInventory().getStack(slot);
      }
    }
    return ItemStack.EMPTY;
  }

  @GameTest(templateName = ARENA, batchId = RELOAD_BATCH, tickLimit = RELOADED + 5)
  public void aDryGunDrawsPowderAndBallFromTheBoxFirst(final TestContext context) {
    final ServerPlayerEntity player = TestPlayers.hunter(context, new BlockPos(2, 2, 2));
    context.runAtTick(
        START,
        () -> {
          player.setStackInHand(Hand.MAIN_HAND, new ItemStack(GunItems.WHEELLOCK_PISTOL));
          context.assertTrue(
              player
                  .getInventory()
                  .insertStack(
                      box(new ItemStack(Items.GUNPOWDER), new ItemStack(GunItems.SILVER_BALL))),
              "the box goes into the bag");
          player.getInventory().insertStack(new ItemStack(Items.GUNPOWDER));
          player.getInventory().insertStack(new ItemStack(GunItems.IRON_BALL));
          context.assertTrue(
              GunShooting.startReload(player, Hand.MAIN_HAND), "a dry gun starts to reload");
        });
    context.runAtTick(
        RELOADED,
        () -> {
          final GunContents gun = GunContents.of(player.getMainHandStack());
          context.assertTrue(
              GunShooting.ready(player, Hand.MAIN_HAND), "the reload leaves the gun ready");
          context.assertTrue(
              gun.chamber().isOf(GunItems.SILVER_BALL), "the ball comes from the box");
          context.assertEquals(19, gun.charge(), "one gunpowder fills the charge");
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

  @GameTest(templateName = ARENA, batchId = CLEAN_BATCH, tickLimit = START + 100)
  public void aCleaningTakesOneUseAndClearsOnlyTheFouling(final TestContext context) {
    final ServerPlayerEntity player = TestPlayers.hunter(context, new BlockPos(2, 2, 2));
    context.runAtTick(
        START,
        () -> {
          final ItemStack gun = new ItemStack(GunItems.WHEELLOCK_PISTOL);
          new GunContents(new ItemStack(GunItems.IRON_BALL), List.of(), 7, 15, 3, false, false)
              .putIn(gun);
          player.setStackInHand(Hand.MAIN_HAND, gun);
          player.setStackInHand(Hand.OFF_HAND, new ItemStack(GunItems.CLEANING_KIT));
          player.interactionManager.interactItem(
              player, player.getServerWorld(), player.getOffHandStack(), Hand.OFF_HAND);
        });
    context.runAtTick(
        START + 90,
        () -> {
          final GunContents gun = GunContents.of(player.getMainHandStack());
          context.assertEquals(0, gun.wear(), "cleaning clears the fouling");
          context.assertEquals(7, gun.charge(), "cleaning keeps the powder");
          context.assertTrue(gun.chamber().isOf(GunItems.IRON_BALL), "cleaning keeps the ball");
          context.assertEquals(
              1, player.getOffHandStack().getDamage(), "a cleaning takes one use of the kit");
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(templateName = ARENA, batchId = SILVER_BATCH, tickLimit = START + 20)
  public void aSilverBallHurtsAVampireMoreThanAnIronOne(final TestContext context) {
    final ServerPlayerEntity shooter = TestPlayers.hunter(context, new BlockPos(3, 2, 3));
    final VampireEntity ironStruck = VampireMobGameTest.still(context, new BlockPos(1, 2, 3));
    final VampireEntity silverStruck = VampireMobGameTest.still(context, new BlockPos(5, 2, 3));
    final float[] before = new float[2];
    context.runAtTick(
        START,
        () -> {
          before[0] = ironStruck.getHealth();
          before[1] = silverStruck.getHealth();
          fire(context, shooter, GunItems.IRON_BALL, ironStruck);
          fire(context, shooter, GunItems.SILVER_BALL, silverStruck);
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
      final Item ball,
      @Nullable final LivingEntity target) {
    SteadyGuns.fire(context, shooter, GunItems.WHEELLOCK_PISTOL, ball, target);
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
          fire(context, hunter, GunItems.IRON_BALL, null);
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
          fire(context, vampire, GunItems.IRON_BALL, villager);
          context.assertTrue(
              Villages.of(context.getWorld())
                  .at(context.getAbsolutePos(VillageSuspicionGameTest.BELL))
                  .isEmpty(),
              "a gunshot adds no suspicion");
          TestPlayers.finish(context, vampire);
        });
  }
}
