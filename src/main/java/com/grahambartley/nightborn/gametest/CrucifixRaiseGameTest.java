package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.config.WardSettings;
import com.grahambartley.nightborn.feeding.FeedingSessions;
import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.goal.WardStandOffGoal;
import com.grahambartley.nightborn.ward.CrucifixRaising;
import com.grahambartley.nightborn.ward.Wards;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class CrucifixRaiseGameTest implements FabricGameTest {

  static final String ARENA = WardGameTest.ARENA;
  static final int SCANNED = WardGameTest.SCANNED;
  static final int REST_LIMIT = 200;
  static final int STAND_OFF = 2;
  static final int LOWERED = WardSettings.CRUCIFIX_RAISE_SECONDS.defaultValue() * 20 + 3;
  static final int RESTED = LOWERED + WardSettings.CRUCIFIX_REST_SECONDS.defaultValue() * 20;

  @GameTest(templateName = ARENA, tickLimit = SCANNED + 5)
  public void aCrucifixThatIsOnlyHeldWardsNoOne(final TestContext context) {
    final VampireEntity vampire = WardGameTest.still(context, new BlockPos(2, 2, 4));
    final ServerPlayerEntity hunter = TestPlayers.human(context, new BlockPos(6, 2, 4));
    hunter.setStackInHand(Hand.MAIN_HAND, new ItemStack(GearItems.GOLD_CRUCIFIX));
    context.runAtTick(
        SCANNED,
        () -> {
          context.assertEquals(
              WardGameTest.strength(vampire, Wards.CRUCIFIX), 0, "a lowered crucifix");
          TestPlayers.finish(context, hunter);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = REST_LIMIT)
  public void aRaisedCrucifixLowersAfterItsTimeAndRestsBeforeItRisesAgain(
      final TestContext context) {
    final VampireEntity vampire = WardGameTest.still(context, new BlockPos(2, 2, 4));
    final ServerPlayerEntity hunter = TestPlayers.human(context, new BlockPos(6, 2, 4));
    hunter.setStackInHand(Hand.MAIN_HAND, new ItemStack(GearItems.SILVER_CRUCIFIX));
    raise(context, hunter, Hand.MAIN_HAND);
    context.runAtTick(
        SCANNED,
        () -> {
          context.assertEquals(WardGameTest.strength(vampire, Wards.CRUCIFIX), 40, "raised");
          context.assertFalse(use(context, hunter, Hand.MAIN_HAND), "raising again does nothing");
        });
    context.runAtTick(
        LOWERED,
        () -> {
          context.assertFalse(CrucifixRaising.raised(hunter), "it lowers after four seconds");
          context.assertTrue(
              hunter.getItemCooldownManager().isCoolingDown(GearItems.SILVER_CRUCIFIX),
              "the item shows its rest");
          context.assertFalse(use(context, hunter, Hand.MAIN_HAND), "it cannot rise while resting");
        });
    context.runAtTick(
        LOWERED + SCANNED,
        () ->
            context.assertEquals(
                WardGameTest.strength(vampire, Wards.CRUCIFIX), 0, "once down it wards no one"));
    context.runAtTick(
        RESTED,
        () -> {
          context.assertTrue(use(context, hunter, Hand.MAIN_HAND), "it rises again once rested");
          TestPlayers.finish(context, hunter);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = 10)
  public void twoPlayersRaiseInTheSameTickAndEachRestsAlone(final TestContext context) {
    final ServerPlayerEntity first = TestPlayers.human(context, new BlockPos(6, 2, 3));
    final ServerPlayerEntity second = TestPlayers.human(context, new BlockPos(6, 2, 5));
    first.setStackInHand(Hand.MAIN_HAND, new ItemStack(GearItems.GOLD_CRUCIFIX));
    second.setStackInHand(Hand.OFF_HAND, new ItemStack(GearItems.SILVER_CRUCIFIX));
    raise(context, first, Hand.MAIN_HAND);
    raise(context, second, Hand.OFF_HAND);
    first.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
    context.runAtTick(
        2,
        () -> {
          context.assertFalse(CrucifixRaising.raised(first), "swapping it away lowers the first");
          context.assertTrue(CrucifixRaising.resting(first), "and starts its rest");
          context.assertTrue(CrucifixRaising.raised(second), "the second stays raised");
          context.assertFalse(CrucifixRaising.resting(second), "and is not resting");
          TestPlayers.finish(context, first, second);
        });
  }

  @GameTest(templateName = ARENA, batchId = WardGameTest.SHORT_RANGE, tickLimit = 30)
  public void aVampireMobStepsBackFromARaisedCrucifixAndComesInWhenItLowers(
      final TestContext context) {
    final VampireEntity vampire = WardGameTest.still(context, new BlockPos(5, 2, 4));
    final ServerPlayerEntity hunter = TestPlayers.human(context, new BlockPos(7, 2, 4));
    hunter.setStackInHand(Hand.MAIN_HAND, new ItemStack(GearItems.GOLD_CRUCIFIX));
    vampire.setTarget(hunter);
    final WardStandOffGoal standOff = new WardStandOffGoal(vampire, 1.0, () -> STAND_OFF);
    context.runAtTick(
        5,
        () -> {
          context.assertFalse(standOff.canStart(), "a lowered crucifix is not backed away from");
          raise(context, hunter, Hand.MAIN_HAND);
          context.assertTrue(standOff.canStart(), "a raised one in reach is");
          vampire.setOnGround(true);
          standOff.start();
          final Path path = vampire.getNavigation().getCurrentPath();
          context.assertTrue(path != null, "it finds a way back");
          context.assertTrue(
              Vec3d.ofBottomCenter(path.getTarget()).distanceTo(hunter.getPos())
                  > vampire.distanceTo(hunter),
              "the way leads away from the holder");
          hunter.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
        });
    context.runAtTick(
        8,
        () -> {
          context.assertFalse(standOff.shouldContinue(), "it comes in again once lowered");
          context.assertTrue(vampire.getTarget() == hunter, "and keeps the same foe");
          TestPlayers.finish(context, hunter);
        });
  }

  static void raise(final TestContext context, final ServerPlayerEntity holder, final Hand hand) {
    context.assertTrue(use(context, holder, hand), "the crucifix is raised");
  }

  private static boolean use(
      final TestContext context, final ServerPlayerEntity holder, final Hand hand) {
    return holder
        .getStackInHand(hand)
        .use(context.getWorld(), holder, hand)
        .getResult()
        .isAccepted();
  }

  @GameTest(templateName = ARENA, batchId = WardGameTest.BITES, tickLimit = TestPlayers.READY + 40)
  public void aVampireCannotBiteTheHolderOfARaisedCrucifix(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(3, 2, 4));
    final ServerPlayerEntity hunter = TestPlayers.human(context, new BlockPos(4, 2, 4));
    hunter.setStackInHand(Hand.OFF_HAND, new ItemStack(GearItems.GOLD_CRUCIFIX));
    context.runAtTick(TestPlayers.READY - 1, () -> raise(context, hunter, Hand.OFF_HAND));
    context.runAtEveryTick(
        () -> {
          if (context.getTick() >= TestPlayers.READY) {
            WardGameTest.hold(context, vampire, hunter);
          }
        });
    context.runAtTick(
        TestPlayers.READY + 30,
        () -> {
          context.assertFalse(FeedingSessions.isFeeding(vampire), "the bite is refused");
          context.assertEquals(hunter.getHealth(), hunter.getMaxHealth(), "the holder is unhurt");
          TestPlayers.finish(context, vampire, hunter);
        });
  }
}
