package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.accessory.AccessoryItems;
import com.grahambartley.nightborn.coffin.CoffinRise;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.GunSidearm;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.gun.GunItems;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.village.Villages;
import com.grahambartley.nightborn.village.WitnessReports;
import com.grahambartley.shared.guns.api.GunContents;
import com.grahambartley.shared.guns.api.GunShooting;
import java.util.List;
import java.util.stream.IntStream;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BundleContentsComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.VindicatorEntity;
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
  static final String BOX_BATCH = "gun-box";
  static final String DAMAGE_BATCH = "gun-damage";
  static final String TIMES_BATCH = "gun-times";
  static final String MISFIRE_BATCH = "gun-misfire";
  static final String HUNTER_BATCH = "gun-hunter";
  static final int PISTOL_RELOAD = 130;
  static final int MUSKETOON_RELOAD = 240;
  static final int CHOKED = 24;
  static final int SHOTS = 40;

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
          context.assertEquals(gun.charge(), 19, "one gunpowder fills the charge");
          final ItemStack box = carriedBox(player);
          context.assertFalse(box.isEmpty(), "the box is still carried");
          context.assertEquals(inBox(box, Items.GUNPOWDER), 0, "the box gave its gunpowder");
          context.assertEquals(inBox(box, GunItems.SILVER_BALL), 0, "the box gave its ball");
          context.assertEquals(
              player.getInventory().count(Items.GUNPOWDER), 1, "the loose gunpowder is kept");
          context.assertEquals(
              player.getInventory().count(GunItems.IRON_BALL), 1, "the loose ball is kept");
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
          context.assertEquals(gun.wear(), 0, "cleaning clears the fouling");
          context.assertEquals(gun.charge(), 7, "cleaning keeps the powder");
          context.assertTrue(gun.chamber().isOf(GunItems.IRON_BALL), "cleaning keeps the ball");
          context.assertEquals(
              player.getOffHandStack().getDamage(), 1, "a cleaning takes one use of the kit");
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

  private static ItemStack charged(final Item gun, final int wear) {
    final ItemStack stack = new ItemStack(gun);
    new GunContents(ItemStack.EMPTY, List.of(), 5, wear, 0, false, false).putIn(stack);
    return stack;
  }

  @GameTest(templateName = ARENA, batchId = BOX_BATCH, tickLimit = RELOADED + 10)
  public void aBallTakenFromABoxIsNotThereForTheNextHand(final TestContext context) {
    final ServerPlayerEntity first = TestPlayers.hunter(context, new BlockPos(2, 2, 2));
    final ServerPlayerEntity second = TestPlayers.hunter(context, new BlockPos(5, 2, 5));
    context.runAtTick(
        START,
        () -> {
          first.setStackInHand(Hand.MAIN_HAND, charged(GunItems.WHEELLOCK_PISTOL, 0));
          second.setStackInHand(Hand.MAIN_HAND, charged(GunItems.WHEELLOCK_PISTOL, 0));
          context.assertTrue(
              first.getInventory().insertStack(box(new ItemStack(GunItems.IRON_BALL))),
              "the box goes into the bag");
          context.assertTrue(
              GunShooting.startReload(first, Hand.MAIN_HAND), "the first hand starts to reload");
        });
    context.runAtTick(
        RELOADED,
        () -> {
          context.assertTrue(
              GunContents.of(first.getMainHandStack()).chamber().isOf(GunItems.IRON_BALL),
              "the first hand loads from the box");
          final ItemStack handed = carriedBox(first).copyAndEmpty();
          context.assertFalse(handed.isEmpty(), "the first hand still carries the box");
          context.assertEquals(inBox(handed, GunItems.IRON_BALL), 0, "the box is empty");
          second.getInventory().insertStack(handed);
          context.assertFalse(
              GunShooting.canReload(second, Hand.MAIN_HAND),
              "the emptied box gives the second hand nothing");
          TestPlayers.finish(context, first, second);
        });
  }

  @GameTest(templateName = ARENA, batchId = DAMAGE_BATCH, tickLimit = START + 20)
  public void anIronBallDealsNineAndWearsTheGun(final TestContext context) {
    final ServerPlayerEntity shooter = TestPlayers.hunter(context, new BlockPos(3, 2, 1));
    final VindicatorEntity target =
        context.spawnEntity(EntityType.VINDICATOR, new BlockPos(3, 2, 5));
    target.setAiDisabled(true);
    context.runAtTick(START, () -> fire(context, shooter, GunItems.IRON_BALL, target));
    context.runAtTick(
        START + 15,
        () -> {
          context.assertEquals(
              target.getMaxHealth() - target.getHealth(), 9.0F, "the damage of an iron ball");
          final ItemStack gun = shooter.getMainHandStack();
          context.assertEquals(GunContents.of(gun).wear(), 1, "a shot fouls the bore once");
          context.assertEquals(gun.getDamage(), 1, "a shot costs one durability");
          TestPlayers.finish(context, shooter);
        });
  }

  @GameTest(templateName = ARENA, batchId = TIMES_BATCH, tickLimit = START + 260)
  public void eachGunReloadsInItsOwnTimeAndAFouledOneSlower(final TestContext context) {
    final ServerPlayerEntity pistol = TestPlayers.hunter(context, new BlockPos(1, 2, 1));
    final ServerPlayerEntity fouled = TestPlayers.hunter(context, new BlockPos(3, 2, 1));
    final ServerPlayerEntity musketoon = TestPlayers.hunter(context, new BlockPos(5, 2, 1));
    final List<ServerPlayerEntity> players = List.of(pistol, fouled, musketoon);
    final long[] took = new long[players.size()];
    context.runAtTick(
        START,
        () -> {
          pistol.setStackInHand(Hand.MAIN_HAND, charged(GunItems.WHEELLOCK_PISTOL, 0));
          pistol.getInventory().insertStack(new ItemStack(GunItems.IRON_BALL, 2));
          fouled.setStackInHand(Hand.MAIN_HAND, charged(GunItems.WHEELLOCK_PISTOL, 18));
          fouled.getInventory().insertStack(new ItemStack(GunItems.IRON_BALL, 2));
          musketoon.setStackInHand(Hand.MAIN_HAND, charged(GunItems.MUSKETOON, 0));
          musketoon.getInventory().insertStack(new ItemStack(GunItems.IRON_SHOT, 2));
          players.forEach(player -> GunShooting.startReload(player, Hand.MAIN_HAND));
        });
    context.runAtEveryTick(
        () -> {
          for (int index = 0; index < took.length; index++) {
            if (took[index] == 0 && GunShooting.loaded(players.get(index), Hand.MAIN_HAND)) {
              took[index] = context.getTick() - START;
            }
          }
        });
    context.runAtTick(
        START + 255,
        () -> {
          assertTook(context, took[0], PISTOL_RELOAD, "a clean pistol");
          assertTook(context, took[1], Math.round(PISTOL_RELOAD * 1.33F), "a fouled pistol");
          assertTook(context, took[2], MUSKETOON_RELOAD, "a clean musketoon");
          context.assertEquals(
              pistol.getInventory().count(GunItems.IRON_BALL), 1, "a pistol takes one ball");
          context.assertEquals(
              musketoon.getInventory().count(GunItems.IRON_SHOT), 1, "a musketoon takes one shot");
          TestPlayers.finish(context, pistol, fouled, musketoon);
        });
  }

  private static void assertTook(
      final TestContext context, final long took, final int ticks, final String gun) {
    context.assertTrue(
        Math.abs(took - ticks) <= 2, gun + " reloads in " + ticks + " ticks, took " + took);
  }

  @GameTest(templateName = ARENA, batchId = MISFIRE_BATCH, tickLimit = START + 5)
  public void aChokedGunMisfiresAndACleanOneNeverDoes(final TestContext context) {
    final ServerPlayerEntity shooter = TestPlayers.hunter(context, new BlockPos(3, 2, 1));
    context.runAtTick(
        START,
        () -> {
          final long choked = misfires(context, shooter, CHOKED);
          context.assertTrue(
              choked > 0 && choked < SHOTS, "a choked gun misfires now and then: " + choked);
          context.assertEquals(misfires(context, shooter, 0), 0L, "misfires of a clean gun");
          TestPlayers.finish(context, shooter);
        });
  }

  private static long misfires(
      final TestContext context, final ServerPlayerEntity shooter, final int wear) {
    return IntStream.range(0, SHOTS)
        .filter(
            shot -> {
              final ItemStack gun = new ItemStack(GunItems.WHEELLOCK_PISTOL);
              new GunContents(
                      new ItemStack(GunItems.IRON_BALL), List.of(), 5, wear, 0, false, false)
                  .putIn(gun);
              shooter.setStackInHand(Hand.MAIN_HAND, gun);
              return GunShooting.fire(context.getWorld(), shooter, Hand.MAIN_HAND, 0.0F, null)
                  == GunShooting.Outcome.MISFIRE;
            })
        .count();
  }

  @GameTest(templateName = ARENA, batchId = HUNTER_BATCH, tickLimit = START + 150)
  public void aHunterFiresAPistolAndReloadsItFromTheBelt(final TestContext context) {
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, new BlockPos(1, 2, 1));
    hunter.setAiDisabled(true);
    TestHunters.unskilled(context, hunter);
    final VampireEntity vampire = VampireMobGameTest.still(context, new BlockPos(6, 2, 6));
    final GunSidearm sidearm = new GunSidearm();
    final int[] rounds = new int[1];
    context.runAtTick(
        START,
        () -> {
          hunter.arm("nightborn:master");
          hunter.belt().fill(hunter.carriedKit(), 0.0F, 1.0F, 1.0F);
          hunter.equipStack(
              EquipmentSlot.OFFHAND, sidearm.stack(hunter, hunter.carriedKit(), false));
          rounds[0] = hunter.belt().rounds();
          context.assertTrue(GunSidearm.fire(hunter, vampire, 0.0F), "the hunter fires");
          context.assertFalse(
              GunShooting.loaded(hunter, Hand.OFF_HAND), "the pistol is spent by the shot");
        });
    context.runAtTick(
        START + 1,
        () -> {
          sidearm.tick(hunter, vampire);
          context.assertTrue(GunShooting.reloading(hunter), "the hunter reloads");
        });
    context.runAtTick(
        START + PISTOL_RELOAD + 10,
        () -> {
          context.assertTrue(
              GunShooting.loaded(hunter, Hand.OFF_HAND), "the reload leaves the pistol loaded");
          context.assertEquals(
              hunter.belt().rounds(), rounds[0] - 1, "the reload takes one round from the belt");
          context.complete();
        });
  }
}
