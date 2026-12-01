package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.blood.BloodAttachment;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.VampireLordEntity;
import com.grahambartley.nightborn.mob.court.BringBloodToHeadGoal;
import com.grahambartley.nightborn.mob.court.CourtHead;
import com.grahambartley.nightborn.mob.court.CourtPlanner;
import com.grahambartley.nightborn.mob.court.CourtTask;
import com.grahambartley.nightborn.mob.home.NightRoutine;
import com.grahambartley.nightborn.mob.household.HouseholdBonds;
import com.grahambartley.nightborn.mob.household.NightPhase;
import com.grahambartley.nightborn.structure.HouseholdArrival;
import com.grahambartley.nightborn.structure.HouseholdRoll;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.SpawnReason;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;

public class CourtGameTest implements FabricGameTest {

  static final String ARENA = VampireLordGameTest.ARENA;
  static final BlockPos THRONE = new BlockPos(4, 2, 4);
  static final BlockPos HOUSEMATE = new BlockPos(5, 2, 4);
  static final int RANGE = 24;
  static final int HUNGRY = 2;
  static final int WELL_FED = 18;

  private static VampireLordEntity lord(final TestContext context, final boolean head) {
    final VampireLordEntity lord = context.spawnEntity(NightbornMobs.VAMPIRE_LORD, THRONE);
    lord.setAiDisabled(true);
    lord.initialize(
        context.getWorld(),
        context.getWorld().getLocalDifficulty(lord.getBlockPos()),
        SpawnReason.STRUCTURE,
        new HouseholdArrival(Map.of(), head));
    lord.settleAt(context.getAbsolutePos(THRONE));
    enlist(context, lord);
    if (head) {
      roll(context).courtHeldBy(home(context), Optional.of(lord.getUuid()));
    }
    return lord;
  }

  private static VampireEntity housemate(final TestContext context) {
    final VampireEntity mate = VampireMobGameTest.still(context, HOUSEMATE);
    mate.settleAt(context.getAbsolutePos(THRONE));
    enlist(context, mate);
    return mate;
  }

  private static HouseholdRoll roll(final TestContext context) {
    return HouseholdRoll.get(context.getWorld().getServer());
  }

  private static GlobalPos home(final TestContext context) {
    return GlobalPos.create(context.getWorld().getRegistryKey(), context.getAbsolutePos(THRONE));
  }

  private static void enlist(final TestContext context, final VampireEntity vampire) {
    roll(context).enlist(home(context), vampire.getUuid());
  }

  @GameTest(templateName = ARENA, tickLimit = 20)
  public void atDuskAHousemateGathersBeforeItsLord(final TestContext context) {
    final VampireLordEntity lord = lord(context, true);
    final VampireEntity mate = housemate(context);
    context.assertTrue(
        CourtHead.over(mate).map(court -> court.head() == lord).orElse(false),
        "the housemate knows its lord as the head it serves");
    context.assertTrue(
        CourtPlanner.attend(mate, NightPhase.GATHER, context.getWorld().getTime(), 40)
            .filter(CourtTask.class::isInstance)
            .isPresent(),
        "at dusk the housemate goes to stand before its lord");
    context.complete();
  }

  @GameTest(templateName = ARENA, tickLimit = 20)
  public void aVampireWhoseHeadHoldsNoCourtLivesAsBefore(final TestContext context) {
    final VampireEntity head = VampireMobGameTest.still(context, THRONE);
    head.householdTie().becomeHead();
    head.settleAt(context.getAbsolutePos(THRONE));
    enlist(context, head);
    final VampireEntity mate = housemate(context);
    context.assertTrue(CourtHead.over(mate).isEmpty(), "a head with no court leads nobody");
    context.assertTrue(
        CourtPlanner.attend(mate, NightPhase.GATHER, context.getWorld().getTime(), 40).isEmpty(),
        "and its household gathers at the heart of the house as before");
    context.complete();
  }

  @GameTest(templateName = ARENA, tickLimit = 20)
  public void aHousemateBringsBloodToItsHungryLord(final TestContext context) {
    final VampireLordEntity lord = lord(context, true);
    final VampireEntity mate = housemate(context);
    BloodAttachment.set(lord, HUNGRY);
    BloodAttachment.set(mate, WELL_FED);
    mate.householdLife().carryTribute(NightRoutine.night(context.getWorld().getTimeOfDay()));
    final BringBloodToHeadGoal goal = new BringBloodToHeadGoal(mate);
    context.assertTrue(goal.canStart(), "a housemate carrying blood seeks out its hungry lord");
    goal.start();
    goal.tick();
    context.assertTrue(
        BloodAttachment.get(lord) > HUNGRY, "the lord drinks the blood his housemate brought");
    context.assertTrue(BloodAttachment.get(mate) < WELL_FED, "the housemate gave of its own blood");
    context.assertFalse(
        mate.householdLife().carriesTribute(NightRoutine.night(context.getWorld().getTimeOfDay())),
        "and carries none now");
    context.complete();
  }

  @GameTest(templateName = ARENA, tickLimit = 20)
  public void aHouseholdMournsItsLordLongerThanAHousemate(final TestContext context) {
    final VampireLordEntity lord = lord(context, true);
    final VampireEntity mate = housemate(context);
    final long now = context.getWorld().getTime();
    final int mourning =
        mate.householdLife()
            .temperament(context.getWorld().getRegistryManager(), mate.getRandom()::nextDouble)
            .mourning();
    context.assertTrue(mourning > 0, "the housemate's temperament mourns at all");
    HouseholdBonds.mourn(context.getWorld(), lord, RANGE);
    context.assertTrue(
        mate.householdLife().grieving(now + mourning * 20L),
        "the household still mourns its lord after it would have stopped for anyone else");
    context.complete();
  }
}
